package com.example.reps

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Config Screen ─────────────────────────────────────────────────────────────

/**
 * Create-or-Edit screen for a single exercise.
 *
 * Pre-fill behaviour:
 *  - [exercise] == null  → blank form  (create mode)
 *  - [exercise] != null  → filled form (edit mode)
 *
 * @param exercise  The exercise to edit, or null when creating a new one.
 * @param onSave    Called with (originalId, title, reps, sets) when the user taps Save.
 * @param onPractice Called with (originalId, title, reps, sets) when the user taps Practice.
 * @param onBack    Called when the user taps the back arrow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(
    exercise: Exercise?,
    onSave: (originalId: Int?, title: String, reps: Int, sets: Int) -> Unit,
    onPractice: (originalId: Int?, title: String, reps: Int, sets: Int) -> Unit,
    onBack: () -> Unit
) {
    // ── Local form state (pre-filled when editing) ────────────────────────────
    var title by remember { mutableStateOf(exercise?.title ?: "") }
    var repsText by remember { mutableStateOf(exercise?.reps?.toString() ?: "") }
    var setsText by remember { mutableStateOf(exercise?.sets?.toString() ?: "") }

    // ── Validation helpers ────────────────────────────────────────────────────
    val titleError = title.isBlank()
    val repsError  = repsText.toIntOrNull() == null || repsText.toInt() <= 0
    val setsError  = setsText.toIntOrNull() == null || setsText.toInt() <= 0
    val canSave    = !titleError && !repsError && !setsError

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (exercise == null) "New Exercise" else "Edit Exercise",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (canSave) {
                                onSave(
                                    exercise?.id,
                                    title.trim(),
                                    repsText.toInt(),
                                    setsText.toInt()
                                )
                            }
                        },
                        enabled = canSave
                    ) {
                        Text(
                            text = "Save",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (canSave) Color.Black else Color.LightGray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ── Section label ─────────────────────────────────────────────────
            Text(
                text = "Exercise Details",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.DarkGray
                )
            )

            // ── Exercise Name ─────────────────────────────────────────────────
            RepSosTextField(
                value           = title,
                onValueChange   = { title = it },
                label           = "Exercise Name",
                placeholder     = "e.g. Bench Press",
                isError         = titleError && title.isNotEmpty(),
                keyboardOptions = KeyboardOptions.Default,
                supportingText  = if (titleError && title.isNotEmpty()) "Name cannot be blank" else null
            )

            // ── Reps ──────────────────────────────────────────────────────────
            RepSosTextField(
                value           = repsText,
                onValueChange   = { repsText = it.filter { c -> c.isDigit() } },
                label           = "Reps",
                placeholder     = "e.g. 12",
                isError         = repsError && repsText.isNotEmpty(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText  = if (repsError && repsText.isNotEmpty()) "Enter a valid number" else null
            )

            // ── Sets ──────────────────────────────────────────────────────────
            RepSosTextField(
                value           = setsText,
                onValueChange   = { setsText = it.filter { c -> c.isDigit() } },
                label           = "Sets",
                placeholder     = "e.g. 3",
                isError         = setsError && setsText.isNotEmpty(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText  = if (setsError && setsText.isNotEmpty()) "Enter a valid number" else null
            )

            Spacer(modifier = Modifier.weight(1f))

            // ── Save button (also available at the bottom for thumb reach) ────
            Button(
                onClick = {
                    if (canSave) {
                        onPractice(exercise?.id, title.trim(), repsText.toInt(), setsText.toInt())
                    }
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor   = Color.White,
                    disabledContainerColor = Color(0xFFE0E0E0),
                    disabledContentColor   = Color.Gray
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Practice",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp)) // Adds a small gap

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ── Reusable styled text field ────────────────────────────────────────────────

@Composable
private fun RepSosTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isError: Boolean,
    keyboardOptions: KeyboardOptions,
    supportingText: String?
) {
    OutlinedTextField(
        value          = value,
        onValueChange  = onValueChange,
        label          = { Text(label) },
        placeholder    = { Text(placeholder, color = Color.LightGray) },
        isError        = isError,
        keyboardOptions = keyboardOptions,
        singleLine     = true,
        modifier       = Modifier.fillMaxWidth(),
        shape          = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = Color.Black,
            unfocusedBorderColor = Color(0xFFE0E0E0),
            errorBorderColor     = MaterialTheme.colorScheme.error,
            focusedLabelColor    = Color.Black,
            unfocusedLabelColor  = Color.Gray,
            cursorColor          = Color.Black
        ),
        supportingText = supportingText?.let {
            { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        }
    )
}
