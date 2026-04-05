package com.example.reps.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the `exercises` table.
 *
 * All suspend functions are called from [viewModelScope] in the ViewModel,
 * so Room executes them on a background thread automatically.
 *
 * [getAllExercises] returns a [kotlinx.coroutines.flow.Flow] so the UI reacts to database changes
 * without polling — Room emits a new list every time a row is inserted,
 * updated, or deleted.
 */
@Dao
interface ExerciseDao {

    /**
     * Observe the full exercise list.
     * Emits a fresh snapshot whenever the table changes.
     */
    @Query("SELECT * FROM exercises ORDER BY id ASC")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    /**
     * Insert a new exercise.
     * [androidx.room.OnConflictStrategy.Companion.REPLACE] means if the same primary key is somehow
     * reused the row is replaced rather than throwing an exception.
     *
     * @return the new rowId (= the auto-generated id).
     */
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    /**
     * Update an existing exercise matched by its primary key.
     * Room matches on `id` automatically because it is the @PrimaryKey.
     */
    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    /**
     * Delete a specific exercise by its entity (matched by primary key).
     */
    @Delete
    suspend fun deleteExercise(exercise: ExerciseEntity)

    /**
     * Convenience: delete by id without needing a full entity object.
     */
    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExerciseById(id: Int)
}