package com.example.reps.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.reps.Exercise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// ── Icon mapper ───────────────────────────────────────────────────────────────

/**
 * Converts a stored icon name string back to a Compose [ImageVector].
 *
 * Extend this map whenever you add new exercise icons to the app.
 * Using a map is faster than reflection and keeps the set of valid names explicit.
 */
private val iconMap: Map<String, ImageVector> = mapOf(
    "FitnessCenter" to Icons.Filled.FitnessCenter,
    "DirectionsRun" to Icons.Filled.DirectionsRun,
    "SelfImprovement" to Icons.Filled.SelfImprovement,
    "Pool" to Icons.Filled.Pool,
    "SportsMartialArts" to Icons.Filled.SportsMartialArts,
    "Rowing" to Icons.Filled.Rowing
)

/** Safe lookup — falls back to a dumbbell icon for unknown names. */
fun iconNameToVector(name: String): ImageVector =
    iconMap[name] ?: Icons.Filled.FitnessCenter

/** Returns the string key used to store an [ImageVector] in the database. */
fun vectorToIconName(icon: ImageVector): String =
    iconMap.entries.firstOrNull { it.value == icon }?.key ?: "FitnessCenter"

// ── Mapper functions ──────────────────────────────────────────────────────────

/** DB entity  →  UI model */
fun ExerciseEntity.toUiModel(): Exercise = Exercise(
    id    = id,
    title = title,
    reps  = reps,
    sets  = sets,
    icon  = iconNameToVector(iconName)
)

/** UI model  →  DB entity */
fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    id       = id,
    title    = title,
    reps     = reps,
    sets     = sets,
    iconName = vectorToIconName(icon)
)

// ── Repository ────────────────────────────────────────────────────────────────

/**
 * Single source of truth between the DAO and the ViewModel.
 *
 * The repository layer:
 *  - Translates between [ExerciseEntity] (DB) and [Exercise] (UI model).
 *  - Hides Room details from the ViewModel.
 *  - Is the right place to add caching, network sync, or other data sources later.
 *
 * @param dao  Injected by the ViewModel factory — never instantiated here directly.
 */
class ExerciseRepository(private val dao: ExerciseDao) {

    /**
     * Observe all exercises as UI models.
     * The [Flow] is cold — collection starts in the ViewModel's [viewModelScope].
     */
    val allExercises: Flow<List<Exercise>> =
        dao.getAllExercises().map { entities -> entities.map { it.toUiModel() } }

    suspend fun insert(exercise: Exercise) {
        dao.insertExercise(exercise.toEntity().copy(id = 0)) // id = 0 → auto-generate
    }

    suspend fun update(exercise: Exercise) {
        dao.updateExercise(exercise.toEntity())
    }

    suspend fun delete(exercise: Exercise) {
        dao.deleteExercise(exercise.toEntity())
    }

    suspend fun deleteById(id: Int) {
        dao.deleteExerciseById(id)
    }
}