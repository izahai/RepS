package com.example.reps

import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.reps.data.ExerciseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ── ViewModel ─────────────────────────────────────────────────────────────────

/**
 * Manages the exercise list and config-screen selection state.
 *
 * Changes from the in-memory version:
 *  - [exercises] is now a [StateFlow] collected from Room via the repository.
 *  - Write operations (insert / update) are launched in [viewModelScope] so they
 *    run on a background coroutine and never block the main thread.
 *  - The ViewModel no longer holds mutable list state itself — Room is the
 *    single source of truth.
 *
 * @param repository  Injected by [ExerciseViewModelFactory].
 */
class ExerciseViewModel(
    private val repository: ExerciseRepository
) : ViewModel() {

    /**
     * Live list of exercises from Room.
     *
     * [stateIn] converts the cold [Flow] from the repository into a hot
     * [StateFlow] that Compose can collect with [collectAsStateWithLifecycle].
     *
     * [SharingStarted.WhileSubscribed(5_000)] keeps the upstream flow active
     * for 5 seconds after the last subscriber disappears — long enough to
     * survive a configuration change (screen rotation) without restarting the
     * Room query.
     */
    val exercises: StateFlow<List<Exercise>> = repository.allExercises
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ── Config-screen selection (unchanged API) ────────────────────────────────

    /** The exercise currently selected for editing; null = create-new mode. */
    var selectedExercise = mutableStateOf<Exercise?>(null)
        private set

    fun selectForCreate() { selectedExercise.value = null }
    fun selectForEdit(exercise: Exercise) { selectedExercise.value = exercise }

    // ── Write operations ───────────────────────────────────────────────────────

    /**
     * Save the config-screen result.
     *  - [originalId] == null → insert a new row.
     *  - [originalId] != null → update the matching row.
     */
    fun saveExercise(originalId: Int?, title: String, reps: Int, sets: Int) {
        viewModelScope.launch {
            if (originalId == null) {
                repository.insert(
                    Exercise(id = 0, title = title, reps = reps, sets = sets)
                )
            } else {
                val existing = exercises.value.firstOrNull { it.id == originalId }
                repository.update(
                    Exercise(
                        id    = originalId,
                        title = title,
                        reps  = reps,
                        sets  = sets,
                        icon  = existing?.icon
                            ?: androidx.compose.material.icons.Icons.Filled.FitnessCenter
                    )
                )
            }
        }
        selectedExercise.value = null
    }

    /** Delete an exercise (e.g. from swipe-to-dismiss). */
    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch { repository.delete(exercise) }
    }
}

// ── ViewModelFactory (no Hilt) ────────────────────────────────────────────────

/**
 * Manual factory — use when NOT using Hilt / Koin.
 *
 * Usage in your Composable:
 * ```kotlin
 * val db      = RepSosDatabase.getInstance(context)
 * val factory = ExerciseViewModelFactory(ExerciseRepository(db.exerciseDao()))
 * val vm: ExerciseViewModel = viewModel(factory = factory)
 * ```
 */
class ExerciseViewModelFactory(
    private val repository: ExerciseRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExerciseViewModel::class.java)) {
            return ExerciseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}