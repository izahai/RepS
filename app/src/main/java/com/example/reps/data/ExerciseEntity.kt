package com.example.reps.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database entity for a single exercise.
 *
 * Why [iconName] is a String:
 * Room can only persist primitive-compatible types. `ImageVector` is a complex
 * Compose object that cannot be serialised. We store the *name* of the
 * Material icon (e.g. "FitnessCenter", "DirectionsRun") and resolve it back
 * to an `ImageVector` in the UI-model mapper inside [ExerciseRepository].
 */
@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,                     // 0 → Room auto-generates the real ID on insert

    val title: String,
    val reps: Int,
    val sets: Int,

    /**
     * Stores the Material Icons name as a plain string.
     * Supported values: "FitnessCenter" | "DirectionsRun"
     * Extend [iconNameToVector] in the mapper file for more icons.
     */
    val iconName: String = "FitnessCenter"
)