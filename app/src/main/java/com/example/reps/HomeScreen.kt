package com.example.reps

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Nav-item model (local to HomeScreen) ──────────────────────────────────────

internal data class NavItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

// ── Home Screen ───────────────────────────────────────────────────────────────

/**
 * Displays the exercise list.
 *
 * @param exercises  Current exercise list to display.
 * @param onAddClick Called when the FAB is tapped (navigate to Config – create mode).
 * @param onCardClick Called when an exercise card is tapped (navigate to Config – edit mode).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    exercises: List<Exercise>,
    connectionText: String,
    onAddClick: () -> Unit,
    onCardClick: (Exercise) -> Unit
) {
    var selectedNavIndex by remember { mutableIntStateOf(0) }

    val navItems = listOf(
        NavItem("Home",    Icons.Filled.Home,      Icons.Outlined.Home),
        NavItem("Sys",     Icons.Filled.Settings,  Icons.Outlined.Settings),
        NavItem("History", Icons.Filled.Refresh,   Icons.Outlined.Refresh),
        NavItem("SOS",     Icons.Filled.CellTower, Icons.Outlined.CellTower)
    )

    Scaffold(
        topBar = { StatusTopBar(connectionText = connectionText) },
        bottomBar = {
            RepSosBottomBar(
                items = navItems,
                selectedIndex = selectedNavIndex,
                onItemSelected = { selectedNavIndex = it }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                shape = CircleShape,
                containerColor = Color.Black,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add Exercise",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 20.dp)
        ) {
            item { GreetingSection() }

            item {
                Text(
                    text = "Today's Workout",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    ),
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            items(exercises, key = { it.id }) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    onClick   = { onCardClick(exercise) }
                )
            }
        }
    }
}

// ── Top Bar ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusTopBar(connectionText: String) {
    TopAppBar(
        title = {
            Text(
                text = "REP-SOS",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                letterSpacing = 2.sp,
                color = Color.Black
            )
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Icon(Icons.Filled.Watch,     "Smartwatch", modifier = Modifier.size(20.dp), tint = Color.Black)
                Icon(Icons.Filled.Bluetooth, "Bluetooth",  modifier = Modifier.size(20.dp), tint = Color.Black)
                Text(connectionText, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

// ── Greeting ──────────────────────────────────────────────────────────────────

@Composable
fun GreetingSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Hello, Phil!",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = Color.Black
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Are you ready?",
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.Gray,
                fontWeight = FontWeight.Normal
            )
        )
    }
}

// ── Exercise Card ─────────────────────────────────────────────────────────────

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(width = 1.dp, color = Color(0xFFE0E0E0), shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = exercise.icon,
                    contentDescription = exercise.title,
                    modifier = Modifier.size(30.dp),
                    tint = Color.Black
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = exercise.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${exercise.reps} reps, ${exercise.sets} sets",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                )
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Edit",
                tint = Color.LightGray,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ── Bottom Navigation ─────────────────────────────────────────────────────────

@Composable
internal fun RepSosBottomBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 0.dp,
        modifier = Modifier.border(width = 1.dp, color = Color(0xFFE0E0E0))
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick  = { onItemSelected(index) },
                icon = {
                    Icon(
                        imageVector = if (selectedIndex == index) item.selectedIcon else item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = Color.Black,
                    selectedTextColor   = Color.Black,
                    unselectedIconColor = Color.LightGray,
                    unselectedTextColor = Color.LightGray,
                    indicatorColor      = Color(0xFFF5F5F5)
                )
            )
        }
    }
}
