package com.example.reps

import android.os.Bundle
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.reps.data.ExerciseRepository
import com.example.reps.data.RepSosDatabase
import com.example.reps.ui.theme.RepsTheme
import java.util.Locale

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

    LaunchedEffect(Unit) {
        viewModel.ensureLanServer(context)
    }
    LaunchedEffect(viewModel.sosAlertEventId.value) {
        if (viewModel.sosAlertActive.value) {
            navController.navigate(Screen.Alert.route) {
                launchSingleTop = true
            }
        }
    }
    LaunchedEffect(viewModel.workoutCompletedEventId.value) {
        if (viewModel.workoutCompleted.value) {
            navController.navigate(Screen.Celebration.route) {
                launchSingleTop = true
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.stopLanServer() }
    }

    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(Screen.Home.route) {
            HomeScreen(
                exercises   = exercises,
                connectionText = if (viewModel.lanConnected.value) "Connected" else "Unconnected",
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
                onSave = { originalId, title, reps, sets ->
                    viewModel.saveExercise(originalId, title, reps, sets)
                    navController.popBackStack()
                },
                onPractice = { _, title, reps, sets ->
                    viewModel.startPracticeSession(title = title, reps = reps, sets = sets)
                    navController.navigate(Screen.Counting.route)
                },
                onBack   = { navController.popBackStack() }
            )
        }

        composable(Screen.Counting.route) {
            val session = viewModel.practiceSession.value
            RepCountSpeaker(repNumber = viewModel.repToSpeak.value)
            CountingScreen(
                exerciseName = session?.title ?: "Exercise",
                currentSet = session?.currentSet ?: 0,
                totalSets = session?.totalSets ?: 0,
                currentReps = session?.currentReps ?: 0,
                targetReps = session?.targetReps ?: 0,
                connectionText = if (viewModel.lanConnected.value) {
                    "Connected"
                } else {
                    "Unconnected"
                },
                lastSignal = viewModel.lastSignal.value,
                onCancel = {
                    viewModel.clearPracticeSession()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Alert.route) {
            SosAlertScreen(
                onDismiss = {
                    viewModel.clearSosAlert()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Celebration.route) {
            CelebrationScreen(
                onGoHome = {
                    viewModel.clearPracticeSession()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun RepCountSpeaker(repNumber: Int?) {
    val context = LocalContext.current
    val ttsReady = remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady.value = true
            }
        }
    }

    LaunchedEffect(ttsReady.value) {
        if (ttsReady.value) {
            tts.language = Locale.getDefault()
        }
    }

    LaunchedEffect(repNumber, ttsReady.value) {
        if (ttsReady.value && repNumber != null) {
            tts.speak(repNumber.toString(), TextToSpeech.QUEUE_FLUSH, null, "rep_$repNumber")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }
}

@androidx.compose.runtime.Composable
private fun SosAlarmPlayer(isActive: Boolean) {
    val context = LocalContext.current

    DisposableEffect(isActive) {
        if (!isActive) {
            onDispose { }
        } else {
            val player = MediaPlayer.create(context, R.raw.sos_sound)?.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                start()
            }

            onDispose {
                player?.stop()
                player?.release()
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun SosAlertScreen(onDismiss: () -> Unit) {
    SosAlarmPlayer(isActive = true)
    AlertScreen(onDismiss = onDismiss)
}
