package com.example.reps

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * UI model for a single exercise.
 *
 * This is the object that Compose screens work with directly.
 * It is intentionally separate from [com.example.reps.data.ExerciseEntity]
 * (the Room DB row) so that Compose never depends on Room types, and Room
 * never depends on Compose types.
 *
 * Conversion between the two is handled by the mapper functions in
 * [com.example.reps.data.ExerciseRepository]:
 *   - ExerciseEntity.toUiModel()  →  Exercise
 *   - Exercise.toEntity()         →  ExerciseEntity
 */
data class Exercise(
    val id: Int = 0,
    val title: String,
    val reps: Int,
    val sets: Int,
    val icon: ImageVector = Icons.Filled.FitnessCenter
)