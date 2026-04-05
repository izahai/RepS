package com.example.reps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.reps.data.ExerciseRepository
import com.example.reps.data.RepSosDatabase
import com.example.reps.ui.theme.RepsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RepsTheme { RepSosApp() }
        }
    }
}

// ── Root composable ───────────────────────────────────────────────────────────

@androidx.compose.runtime.Composable
fun RepSosApp() {
    val navController = rememberNavController()

    // ── Manual DI (no Hilt) ───────────────────────────────────────────────────
    val context    = androidx.compose.ui.platform.LocalContext.current
    val database   = RepSosDatabase.getInstance(context)
    val repository = ExerciseRepository(database.exerciseDao())
    val factory    = ExerciseViewModelFactory(repository)

    // Scoped to the NavGraph; survives configuration changes
    val viewModel: ExerciseViewModel = viewModel(factory = factory)

    // Collect the Room-backed StateFlow as Compose State
    val exercises by viewModel.exercises.collectAsState()

    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(Screen.Home.route) {
            HomeScreen(
                exercises   = exercises,
                onAddClick  = {
                    viewModel.selectForCreate()
                    navController.navigate(Screen.Config.route)
                },
                onCardClick = { exercise ->
                    viewModel.selectForEdit(exercise)
                    navController.navigate(Screen.Config.route)
                }
            )
        }

        composable(Screen.Config.route) {
            ConfigScreen(
                exercise = viewModel.selectedExercise.value,
                onSave   = { originalId, title, reps, sets ->
                    viewModel.saveExercise(originalId, title, reps, sets)
                    navController.popBackStack()
                },
                onBack   = { navController.popBackStack() }
            )
        }
    }
}