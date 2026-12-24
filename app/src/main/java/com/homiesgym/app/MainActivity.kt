package com.homiesgym.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
    Workout("push", "Push strength", "Chest · Shoulders · Triceps", 42, level = "Intermediate", calories = 260),
    Workout("pull", "Pull strength", "Back · Biceps", 38, level = "Intermediate", calories = 230),
    Workout("legs", "Leg day", "Quads · Hamstrings · Glutes", 48, level = "Intermediate", calories = 310),
    Workout("hiit", "Conditioning", "Full body · Cardio", 25, premium = true, level = "All levels", calories = 240),
    Workout("mobility", "Mobility reset", "Flexibility · Recovery", 20, premium = true, level = "All levels", calories = 90)
)

private data class Exercise(val name: String, val detail: String)
private fun exercisesFor(workout: Workout) = when (workout.id) {
    "push" -> listOf(Exercise("Push-ups", "3 sets · 12 reps"), Exercise("Dumbbell shoulder press", "3 sets · 10 reps"), Exercise("Incline press", "3 sets · 10 reps"), Exercise("Triceps extensions", "3 sets · 12 reps"))
    "pull" -> listOf(Exercise("Lat pulldown", "3 sets · 12 reps"), Exercise("Seated cable row", "3 sets · 10 reps"), Exercise("Dumbbell row", "3 sets · 10 reps"), Exercise("Biceps curls", "3 sets · 12 reps"))
    "legs" -> listOf(Exercise("Bodyweight squats", "3 sets · 15 reps"), Exercise("Goblet squats", "3 sets · 10 reps"), Exercise("Romanian deadlift", "3 sets · 10 reps"), Exercise("Calf raises", "3 sets · 15 reps"))
    "hiit" -> listOf(Exercise("Jumping jacks", "3 rounds · 40 sec"), Exercise("Mountain climbers", "3 rounds · 30 sec"), Exercise("High knees", "3 rounds · 30 sec"), Exercise("Bodyweight squats", "3 rounds · 15 reps"))
    else -> listOf(Exercise("Cat-cow stretch", "2 rounds · 8 reps"), Exercise("World's greatest stretch", "2 rounds · 5 each side"), Exercise("Hip flexor stretch", "2 rounds · 30 sec"), Exercise("Thoracic rotations", "2 rounds · 8 reps"))
}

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
    var sessionStarted by remember { mutableStateOf(false) }
    var completedExercises by remember { mutableStateOf(setOf<String>()) }
    var showPaywall by remember { mutableStateOf(false) }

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
                            Text(when(tab) { "Today" -> "Let's get stronger."; "Train" -> "Find your session."; else -> "Your consistency." }, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Text("YOUR TRAINING SPACE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        }
                        Box(Modifier.size(46.dp).background(Panel, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                            Text("H", color = Lime, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                when (tab) {
                    "Today" -> {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = Lime), shape = RoundedCornerShape(24.dp)) {
                                Column(Modifier.fillMaxWidth().padding(22.dp)) {
                                    Text("YOUR DAILY MISSION", color = Ink.copy(alpha = .65f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                    Spacer(Modifier.height(12.dp))
                                    Text("Show up.\nGet stronger.", color = Ink, fontSize = 31.sp, lineHeight = 35.sp, fontWeight = FontWeight.Black)
                                    Spacer(Modifier.height(8.dp))
                                    Text("A focused session beats a perfect plan.", color = Ink.copy(alpha = .72f))
                                    Spacer(Modifier.height(18.dp))
                                    Button(onClick = { selected = workouts.first(); completedExercises = emptySet(); sessionStarted = false },
                                        colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
                                        shape = RoundedCornerShape(14.dp)) { Text("START WORKOUT  →", fontWeight = FontWeight.Bold) }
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
                        items(workouts) { workout -> WorkoutCard(workout, premium) {
                            if (workout.premium && !premium) showPaywall = true
                            else { selected = workout; completedExercises = emptySet(); sessionStarted = false }
                        } }
                        if (!premium) {
                            item {
                                OutlinedButton(onClick = { showPaywall = true }, modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Lime)) {
                                    Text("UNLOCK HOMIES PRO  ↗")
                                }
                            }
                        }
                    }
                    "Train" -> {
                        item { SectionHeading("Training library", "FIND YOUR NEXT SESSION") }
                        items(workouts) { workout -> WorkoutCard(workout, premium) {
                            if (workout.premium && !premium) showPaywall = true
                            else { selected = workout; completedExercises = emptySet(); sessionStarted = false }
                        } }
                    }
                    else -> {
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
                        item { SectionHeading("Your weekly target", "AIM FOR 4 SESSIONS") }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Workout consistency", fontWeight = FontWeight.SemiBold)
                                        Text("${minOf(state.workouts, 4)}/4", color = Lime, fontWeight = FontWeight.Bold)
                                    }
                                    LinearProgressIndicator(progress = { minOf(state.workouts, 4) / 4f },
                                        modifier = Modifier.fillMaxWidth().height(8.dp), color = Lime, trackColor = Color(0xFF354034))
                                    Text("Complete a session to keep your momentum going.", color = Muted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                item { Text("BUILT TO KEEP YOU MOVING.", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp) }
            }
        }
    }

    selected?.let { workout ->
        val exercises = remember(workout.id) { exercisesFor(workout) }
        AlertDialog(
            onDismissRequest = { selected = null; sessionStarted = false },
            containerColor = Panel,
            title = { Text(if (sessionStarted) "Your session" else workout.name, color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${workout.minutes} MIN  ·  ABOUT ${workout.calories} KCAL", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(workout.muscle, color = Muted, fontSize = 12.sp)
                    HorizontalDivider(color = Color(0xFF354034))
                    exercises.forEachIndexed { index, exercise ->
                        Row(Modifier.fillMaxWidth().clickable {
                            completedExercises = if (exercise.name in completedExercises) completedExercises - exercise.name else completedExercises + exercise.name
                        }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = exercise.name in completedExercises, onCheckedChange = {
                                completedExercises = if (it) completedExercises + exercise.name else completedExercises - exercise.name
                            }, colors = CheckboxDefaults.colors(checkedColor = Lime, checkmarkColor = Ink))
                            Column(Modifier.weight(1f)) {
                                Text(exercise.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(exercise.detail, color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                    if (sessionStarted) Text("${completedExercises.size} of ${exercises.size} exercises checked", color = Lime, fontSize = 12.sp)
                }
            },
            confirmButton = {
                if (!sessionStarted) {
                    Button(onClick = { sessionStarted = true }, enabled = !workout.premium || premium) { Text("BEGIN SESSION") }
                } else {
                    Button(onClick = {
                        scope.launch { repo.complete(workout.minutes) }
                        selected = null
                        sessionStarted = false
                    }, enabled = completedExercises.isNotEmpty()) { Text("FINISH & LOG") }
                }
            },
            dismissButton = { TextButton(onClick = { selected = null; sessionStarted = false }) { Text("CLOSE") } }
        )
    }

    if (showPaywall) {
        AlertDialog(
            onDismissRequest = { showPaywall = false },
            containerColor = Panel,
            title = { Text("HOMIES PRO", color = Lime, fontWeight = FontWeight.Black) },
            text = { Text("Unlock every training plan and keep building your routine. Subscription availability depends on Google Play product setup.", color = Muted) },
            confirmButton = { Button(onClick = { billing.launch(context as Activity); showPaywall = false }) { Text("CONTINUE") } },
            dismissButton = { TextButton(onClick = { showPaywall = false }) { Text("MAYBE LATER") } }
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
                Text("${workout.minutes} MIN  ·  ${if (workout.premium && !premium) "HOMIES PRO" else workout.level.uppercase()}", color = Lime, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Text("→", color = Lime, fontSize = 22.sp)
        }
    }
}
