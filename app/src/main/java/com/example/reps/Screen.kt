package com.example.reps

// ── Navigation Routes ─────────────────────────────────────────────────────────

/**
 * Sealed class that defines every navigation destination in the app.
 *
 * Using a sealed class (rather than raw strings) gives compile-time safety:
 * adding a new screen forces you to handle it everywhere it is referenced.
 */
sealed class Screen(val route: String) {

    /** The main exercise-list / home screen. */
    object Home : Screen("home")

    /**
     * The create-or-edit configuration screen.
     *
     * No arguments are embedded in the route itself; data is shared through
     * the ViewModel so there is no 100-character URL-encoding headache.
     */
    object Config : Screen("config")

    /** Live rep counting screen started from the practice flow. */
    object Counting : Screen("counting")

    /** Full-screen SOS alert state. */
    object Alert : Screen("alert")

    /** Celebration screen shown when exercise is completed. */
    object Celebration : Screen("celebration")
}
