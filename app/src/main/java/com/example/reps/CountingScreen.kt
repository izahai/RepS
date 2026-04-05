package com.example.reps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

@Composable
fun CountingScreen(
    exerciseName: String,
    currentSet: Int,
    totalSets: Int,
    currentReps: Int,
    targetReps: Int,
    connectionText: String,
    lastSignal: String,
    onCancel: () -> Unit
) {
    val safeTarget = if (targetReps <= 0) 1 else targetReps
    val progress = min(currentReps.toFloat() / safeTarget.toFloat(), 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = exerciseName,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(280.dp),
                    color = Color(0xFFE5E5E5),
                    strokeWidth = 14.dp,
                    trackColor = Color.Transparent
                )
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(280.dp),
                    color = Color.Black,
                    strokeWidth = 14.dp,
                    trackColor = Color.Transparent
                )

                Surface(
                    modifier = Modifier
                        .size(232.dp)
                        .border(1.dp, Color(0xFFE0E0E0), CircleShape),
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Set $currentSet/$totalSets",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.Gray,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "%02d".format(currentReps),
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = targetReps.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Watch, contentDescription = "Smartwatch", tint = Color.Black)
            Spacer(modifier = Modifier.size(8.dp))
            Icon(Icons.Filled.Bluetooth, contentDescription = "Bluetooth", tint = Color.Black)
            Spacer(modifier = Modifier.size(8.dp))
            Text(connectionText, color = Color.Black, fontWeight = FontWeight.Medium)
        }

        Text(
            text = "Last signal: $lastSignal",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.DarkGray,
                fontWeight = FontWeight.Medium
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionTile(
                modifier = Modifier.weight(1f),
                icon = { Icon(Icons.Filled.PlayArrow, contentDescription = "Count Reps", modifier = Modifier.size(36.dp)) },
                label = "Count Reps"
            )

            ActionTile(
                modifier = Modifier.weight(0.65f),
                icon = { Icon(Icons.Filled.CellTower, contentDescription = "SOS", modifier = Modifier.size(32.dp)) },
                label = "SOS"
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text(text = "Cancel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun ActionTile(
    modifier: Modifier,
    icon: @Composable () -> Unit,
    label: String
) {
    Column(
        modifier = modifier
            .height(124.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(16.dp))
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = Color.Black,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
