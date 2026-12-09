package com.bernardotxr.gymassistant.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.bernardotxr.gymassistant.data.*

@Composable
fun EditorHeader(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
        Spacer(Modifier.width(6.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ExerciseImage(id: String, frame: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AsyncImage(model = ImageRequest.Builder(context).data("file:///android_asset/exercises/$id-$frame.svg").crossfade(false).build(),
        contentDescription = null, modifier = modifier, contentScale = ContentScale.Fit)
}

@Composable
fun GymEditor(previous: SessionWithExercises?, onBack: () -> Unit, onSave: (Map<String, Int>) -> Unit) {
    var muscle by remember { mutableStateOf("All") }
    val selected = remember(previous?.session?.id) { mutableStateMapOf<String, Int>().apply { previous?.exercises?.forEach { put(it.exerciseId, it.sets) } } }
    var details by remember { mutableStateOf<Exercise?>(null) }
    val available = remember(previous) { Catalog.withPreviouslyLogged(previous?.exercises.orEmpty()) }
    val visible = remember(muscle, available) { available.filter { muscle == "All" || it.muscle == muscle } }
    Column(Modifier.fillMaxSize().padding(top = 12.dp)) {
        EditorHeader("Gym", onBack)
        Text("Choose exercises", modifier = Modifier.padding(start = 22.dp, top = 7.dp, bottom = 10.dp), style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf("All") + Catalog.muscles).forEach { category ->
                FilterChip(selected = muscle == category, onClick = { muscle = category }, label = { Text(category) },
                    shape = RoundedCornerShape(50), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryText, selectedLabelColor = Background,
                        containerColor = SurfaceColor, labelColor = SecondaryText), border = null)
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(visible, key = { it.id }) { exercise ->
                ExerciseCard(exercise, selected[exercise.id] ?: 0, onInfo = { details = exercise }, onChange = { count ->
                    if (count <= 0) selected.remove(exercise.id) else selected[exercise.id] = count.coerceAtMost(999)
                })
            }
        }
        Surface(color = Background, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 16.dp)) {
                Button(onClick = { onSave(selected.toMap()) }, enabled = selected.isNotEmpty(), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(if (selected.isEmpty()) "Select an exercise" else "Save · ${selected.size} ${if (selected.size == 1) "exercise" else "exercises"} · ${selected.values.sum()} ${if (selected.values.sum() == 1) "set" else "sets"}", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    details?.let { e ->
        AlertDialog(onDismissRequest = { details = null }, containerColor = SurfaceColor, title = { Text(e.name) },
            text = {
                Column {
                    Text("${e.muscle}  ·  ${e.equipment}", color = SecondaryText, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            ExerciseImage(e.id, 1, Modifier.fillMaxWidth().height(130.dp)); Text("START", color = SecondaryText, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            ExerciseImage(e.id, 3, Modifier.fillMaxWidth().height(130.dp)); Text("FINISH", color = SecondaryText, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { details = null }) { Text("Close") } })
    }
}

@Composable
private fun ExerciseCard(exercise: Exercise, sets: Int, onInfo: () -> Unit, onChange: (Int) -> Unit) {
    Surface(color = if (sets > 0) SurfaceRaised else SurfaceColor, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth(),
        border = if (sets > 0) BorderStroke(1.dp, SecondaryText) else null) {
        Column(Modifier.padding(10.dp)) {
            Box(Modifier.fillMaxWidth().height(105.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onInfo), contentAlignment = Alignment.Center) {
                ExerciseImage(exercise.id, 1, Modifier.fillMaxSize().padding(4.dp))
                Icon(Icons.Default.Info, "View exercise", modifier = Modifier.align(Alignment.TopEnd).size(18.dp), tint = MutedText)
            }
            Spacer(Modifier.height(5.dp))
            Text(exercise.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(exercise.equipment, style = MaterialTheme.typography.labelSmall, color = SecondaryText, maxLines = 1)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                SmallCounterButton(Icons.Default.Remove, "Remove set", enabled = sets > 0) { onChange(sets - 1) }
                Text(if (sets == 1) "1 set" else "$sets sets", style = MaterialTheme.typography.labelMedium, color = if (sets > 0) PrimaryText else MutedText)
                SmallCounterButton(Icons.Default.Add, "Add set") { onChange(sets + 1) }
            }
        }
    }
}

@Composable
private fun SmallCounterButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(36.dp).clip(CircleShape).background(if (enabled) Border else SurfaceColor)) {
        Icon(icon, label, Modifier.size(18.dp), tint = if (enabled) PrimaryText else MutedText)
    }
}

@Composable
fun CardioEditor(previous: SessionWithExercises?, onBack: () -> Unit, onSave: (String, Long, Long) -> Unit) {
    var type by remember(previous?.session?.id) { mutableStateOf(previous?.session?.type ?: ActivityType.RUN) }
    var minutes by remember(previous?.session?.id) { mutableStateOf(previous?.session?.durationSeconds?.let { "${it / 60}" } ?: "") }
    var seconds by remember(previous?.session?.id) { mutableStateOf(previous?.session?.durationSeconds?.let { "${it % 60}" } ?: "") }
    var distance by remember(previous?.session?.id) { mutableStateOf(previous?.session?.distanceMeters?.let { Metrics.km(it) } ?: "") }
    val minuteCount = minutes.toLongOrNull()
    val secondCount = if (seconds.isBlank()) 0L else seconds.toLongOrNull()
    val duration = if (minuteCount != null && minuteCount in 0L..100_000L && secondCount != null && secondCount in 0L..59L) minuteCount * 60 + secondCount else null
    val meters = Metrics.distanceMeters(distance)
    val valid = duration != null && duration > 0 && meters != null && meters > 0
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 12.dp, bottom = 24.dp)) {
        EditorHeader("Cardio", onBack)
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(ActivityType.RUN, ActivityType.BIKE).forEach { option ->
                val chosen = type == option
                Surface(onClick = { type = option }, color = if (chosen) PrimaryText else SurfaceColor, contentColor = if (chosen) Background else SecondaryText,
                    shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(activityIcon(option), null, Modifier.size(28.dp)); Spacer(Modifier.height(7.dp)); Text(activityName(option), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("DURATION", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = minutes, onValueChange = { if (it.all(Char::isDigit)) minutes = it }, label = { Text("Minutes") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f).testTag("minutes_input"))
            OutlinedTextField(value = seconds, onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) seconds = it }, label = { Text("Seconds") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("DISTANCE", style = MaterialTheme.typography.labelSmall, color = SecondaryText)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = distance, onValueChange = { distance = it }, label = { Text("Kilometres") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth().testTag("distance_input"))
        Spacer(Modifier.height(20.dp))
        if (valid) {
            Surface(color = SurfaceColor, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("PACE", color = SecondaryText, style = MaterialTheme.typography.labelSmall); Text("${Metrics.pace(duration!!, meters!!)} /km", style = MaterialTheme.typography.titleLarge) }
                    if (type == ActivityType.BIKE) Column(horizontalAlignment = Alignment.End) {
                        Text("SPEED", color = SecondaryText, style = MaterialTheme.typography.labelSmall); Text("${Metrics.speed(duration!!, meters!!)} km/h", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
        Spacer(Modifier.height(30.dp))
        Button(onClick = { if (valid) onSave(type, duration!!, meters!!) }, enabled = valid, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) { Text("Save session", fontWeight = FontWeight.SemiBold) }
    }
}
