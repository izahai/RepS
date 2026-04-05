package com.example.reps.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The single Room database for the app.
 *
 * Design notes:
 *  - [version] must be incremented every time the schema changes.
 *    Pair every bump with a [androidx.room.migration.Migration] object or set
 *    `fallbackToDestructiveMigration()` during development (see [create]).
 *  - The companion object holds a volatile singleton so only one database
 *    connection is ever open at a time.
 */
@Database(
    entities = [ExerciseEntity::class],
    version  = 1,
    exportSchema = true          // generates schema JSON for version-control auditing
)
abstract class RepSosDatabase : RoomDatabase() {

    /** Entry point for all exercise queries. */
    abstract fun exerciseDao(): ExerciseDao

    companion object {

        // @Volatile ensures the value is always read from / written to main memory,
        // never cached in a CPU register, so all threads see the latest value.
        @Volatile
        private var INSTANCE: RepSosDatabase? = null

        /**
         * Returns the singleton database instance, creating it on first call.
         *
         * Call this once in [Application.onCreate] or via a DI graph and pass
         * the result down to repositories / ViewModels.
         *
         * During development you can append `.fallbackToDestructiveMigration()`
         * so schema changes wipe + rebuild the DB instead of crashing.
         * Remove that for production and write proper [Migration]s instead.
         */
        fun getInstance(context: Context): RepSosDatabase {
            // Double-checked locking pattern: fast path (no lock) for subsequent calls.
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): RepSosDatabase =
            Room.databaseBuilder(
                context.applicationContext,   // never leak an Activity context
                RepSosDatabase::class.java,
                "rep_sos_database"
            )
                // ── Development safety net ────────────────────────────────────────
                // Replace with real Migration objects before shipping to production.
                .fallbackToDestructiveMigration()
                .build()
    }
}