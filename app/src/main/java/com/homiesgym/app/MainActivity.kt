package com.homiesgym.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homiesgym.app.billing.BillingManager
import com.homiesgym.app.data.AppState
import com.homiesgym.app.data.GymRepository
import com.homiesgym.app.data.Workout
import kotlinx.coroutines.launch

private val Ink = Color(0xFF101310)
private val Panel = Color(0xFF1B211B)
private val Lime = Color(0xFFC5F36A)
private val Muted = Color(0xFF9AA397)
private val workouts = listOf(
    Workout("push", "Push strength", "Chest · Shoulders · Triceps", 42),
    Workout("pull", "Pull strength", "Back · Biceps", 38),
    Workout("legs", "Leg day", "Quads · Hamstrings · Glutes", 48),
    Workout("hiit", "Conditioning", "Full body · Cardio", 25, true),
    Workout("mobility", "Mobility reset", "Flexibility · Recovery", 20, true)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HomiesApp() }
    }
}

@Composable
private fun HomiesApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repo = remember { GymRepository(context) }
    val state by repo.state.collectAsState(initial = AppState())
    val billing = remember { BillingManager(context) }
    val premium by billing.premium.collectAsState()
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<Workout?>(null) }
    var tab by remember { mutableStateOf("Today") }

    LaunchedEffect(Unit) { billing.connect() }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink, surface = Panel, primary = Lime,
            onPrimary = Ink, onBackground = Color(0xFFF3F5EF),
            onSurface = Color(0xFFF3F5EF), secondary = Muted
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Lime) {
                    listOf("Today", "Train", "Progress").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Text(when(item) { "Today" -> "⌂"; "Train" -> "↗"; else -> "◷" }, fontSize = 19.sp) },
                            label = { Text(item) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lime, selectedTextColor = Lime,
                                indicatorColor = Color(0xFF303A28),
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("HOMIES", color = Lime, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                            Text("Let's get stronger.", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Text("YOUR TRAINING SPACE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        }
                        Box(Modifier.size(46.dp).background(Panel, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                            Text("H", color = Lime, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                if (tab == "Today") {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Lime), shape = RoundedCornerShape(24.dp)) {
                            Column(Modifier.fillMaxWidth().padding(22.dp)) {
                                Text("YOUR DAILY MISSION", color = Ink.copy(alpha = .65f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("Show up.\nGet stronger.", color = Ink, fontSize = 31.sp, lineHeight = 35.sp, fontWeight = FontWeight.Black)
                                Spacer(Modifier.height(8.dp))
                                Text("A focused session beats a perfect plan.", color = Ink.copy(alpha = .72f))
                                Spacer(Modifier.height(18.dp))
                                Button(
                                    onClick = { selected = workouts.first() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp)
                                ) { Text("START WORKOUT  →", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricCard("STREAK", "${state.streak}", "days", Modifier.weight(1f))
                            MetricCard("WORKOUTS", "${state.workouts}", "completed", Modifier.weight(1f))
                            MetricCard("TIME", "${state.minutes}", "minutes", Modifier.weight(1f))
                        }
                    }
                    item { SectionHeading("Made for today", "PICK YOUR SESSION") }
                    items(workouts.size) { index -> WorkoutCard(workouts[index], premium) { selected = workouts[index] } }
                    if (!premium) {
                        item {
                            OutlinedButton(
                                onClick = { billing.launch(context as Activity) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Lime)
                            ) { Text("UNLOCK HOMIES PRO  ↗") }
                        }
                    }
                } else if (tab == "Train") {
                    item { SectionHeading("Training library", "FIND YOUR NEXT SESSION") }
                    items(workouts.size) { index -> WorkoutCard(workouts[index], premium) { selected = workouts[index] } }
                } else {
                    item { SectionHeading("Your consistency", "SMALL WINS ADD UP") }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("ALL-TIME ACTIVITY", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                                Text("${state.workouts} sessions", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                                Text("${state.minutes} training minutes logged", color = Muted)
                                HorizontalDivider(color = Color(0xFF354034))
                                Text("${state.streak} day streak", color = Lime, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item { Text("BUILT TO KEEP YOU MOVING.", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp) }
            }
        }
    }

    selected?.let { workout ->
        AlertDialog(
            onDismissRequest = { selected = null },
            containerColor = Panel,
            title = { Text(workout.name, color = Color.White) },
            text = { Text("${workout.muscle}\n\n${workout.minutes} minute session", color = Muted) },
            confirmButton = {
                Button(
                    enabled = !workout.premium || premium,
                    onClick = {
                        scope.launch { repo.complete(workout.minutes) }
                        selected = null
                    }
                ) { Text("LOG COMPLETED") }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("NOT NOW") } }
        )
    }
}

@Composable
private fun MetricCard(label: String, value: String, suffix: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(value, color = Lime, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text(suffix, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SectionHeading(title: String, eyebrow: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(eyebrow, color = Muted, fontSize = 10.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold)
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WorkoutCard(workout: Workout, premium: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Color(0xFF303A28), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text("↗", color = Lime, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(workout.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(workout.muscle, color = Muted, fontSize = 11.sp)
                Text("${workout.minutes} MIN  ·  ${if (workout.premium && !premium) "PRO" else "ALL LEVELS"}", color = Lime, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Text("→", color = Lime, fontSize = 22.sp)
        }
    }
}
