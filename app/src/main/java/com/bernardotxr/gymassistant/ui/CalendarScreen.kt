package com.bernardotxr.gymassistant.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernardotxr.gymassistant.data.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

fun activityIcon(type: String): ImageVector = when (type) {
    ActivityType.GYM -> Icons.Default.FitnessCenter
    ActivityType.RUN -> Icons.Default.DirectionsRun
    ActivityType.BIKE -> Icons.Default.PedalBike
    ActivityType.VOLLEY -> Icons.Default.SportsVolleyball
    else -> Icons.Default.MonitorWeight
}
fun activityName(type: String): String = when (type) {
    ActivityType.GYM -> "Gym"
    ActivityType.RUN -> "Run"
    ActivityType.BIKE -> "Bike"
    ActivityType.VOLLEY -> "Volleyball"
    else -> "Weight"
}

@Composable
fun AppHeader(title: String, onSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("GYM ASSISTANT", style = MaterialTheme.typography.labelSmall, letterSpacing = 2.sp, color = SecondaryText)
            Spacer(Modifier.height(2.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        }
        IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings", tint = SecondaryText) }
    }
}

@Composable
fun CalendarScreen(
    selectedDate: LocalDate, sessions: List<SessionWithExercises>, weights: List<WeightEntity>,
    onDateSelected: (LocalDate) -> Unit, onAddSession: () -> Unit, onWeight: () -> Unit,
    onSession: (SessionWithExercises) -> Unit, onDeleteSession: (SessionWithExercises) -> Unit, onSettings: () -> Unit
) {
    val month = YearMonth.from(selectedDate)
    val sessionDates = remember(sessions) { sessions.groupBy { it.session.date } }
    val weightDates = remember(weights) { weights.associateBy { it.date } }
    val daySessions = sessionDates[selectedDate.toString()].orEmpty()
    val weight = weightDates[selectedDate.toString()]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 24.dp)) {
        AppHeader("Calendar", onSettings)
        Spacer(Modifier.height(20.dp))
        Surface(color = SurfaceColor, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 13.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)), modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Row {
                        IconButton(onClick = { val m = month.minusMonths(1); onDateSelected(m.atDay(selectedDate.dayOfMonth.coerceAtMost(m.lengthOfMonth()))) }, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.ChevronLeft, "Previous month") }
                        IconButton(onClick = { val m = month.plusMonths(1); onDateSelected(m.atDay(selectedDate.dayOfMonth.coerceAtMost(m.lengthOfMonth()))) }, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.ChevronRight, "Next month") }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                        Box(Modifier.weight(1f).height(24.dp), contentAlignment = Alignment.Center) { Text(label, color = MutedText, style = MaterialTheme.typography.labelSmall) }
                    }
                }
                val start = month.atDay(1).dayOfWeek.value - 1
                val weeks = (start + month.lengthOfMonth() + 6) / 7
                repeat(weeks) { week ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) { col ->
                            val day = week * 7 + col - start + 1
                            if (day in 1..month.lengthOfMonth()) {
                                val date = month.atDay(day)
                                val types = sessionDates[date.toString()].orEmpty().map { it.session.type }.distinct()
                                val hasWeight = weightDates.containsKey(date.toString())
                                DayCell(date, date == selectedDate, date == LocalDate.now(), types, hasWeight, Modifier.weight(1f), { onDateSelected(date) })
                            } else Spacer(Modifier.weight(1f).height(47.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(23.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(if (selectedDate == LocalDate.now()) "TODAY" else selectedDate.dayOfWeek.name, color = SecondaryText, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                Text(selectedDate.format(DateTimeFormatter.ofPattern("MMMM d", Locale.ENGLISH)), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
            if (selectedDate != LocalDate.now()) TextButton(onClick = { onDateSelected(LocalDate.now()) }) { Text("Today") }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(onClick = onAddSession, color = PrimaryText, contentColor = Background, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.Add, null, Modifier.size(19.dp)); Spacer(Modifier.width(6.dp)); Text("Session", fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
            Surface(onClick = onWeight, color = SurfaceRaised, contentColor = PrimaryText, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.MonitorWeight, null, Modifier.size(19.dp)); Spacer(Modifier.width(6.dp)); Text(if (weight == null) "Weight" else "${Metrics.kg(weight.grams)} kg", maxLines = 1)
                }
            }
        }
        if (daySessions.isEmpty() && weight == null) {
            Box(Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) { Text("No entries yet", color = MutedText, style = MaterialTheme.typography.bodyMedium) }
        } else {
            Spacer(Modifier.height(14.dp))
            daySessions.forEach { item ->
                SessionRow(item, onClick = { onSession(item) }, onDelete = { onDeleteSession(item) })
                Spacer(Modifier.height(8.dp))
            }
            if (weight != null) {
                Surface(onClick = onWeight, shape = RoundedCornerShape(15.dp), color = SurfaceColor, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonitorWeight, null, tint = SecondaryText); Spacer(Modifier.width(14.dp))
                        Text("Weight", modifier = Modifier.weight(1f)); Text("${Metrics.kg(weight.grams)} kg", color = SecondaryText)
                        Spacer(Modifier.width(8.dp)); Icon(Icons.Default.ChevronRight, "Edit weight", tint = MutedText)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, selected: Boolean, today: Boolean, types: List<String>, hasWeight: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val fullDescription = date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH)) +
        (if (types.isNotEmpty()) ", " + types.joinToString(", ") { activityName(it) } else "") + if (hasWeight) ", weight recorded" else ""
    Column(modifier.height(47.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).semantics { contentDescription = fullDescription }, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(29.dp).clip(CircleShape).background(if (selected) PrimaryText else Color.Transparent)
            .then(if (today && !selected) Modifier.border(1.dp, SecondaryText, CircleShape) else Modifier), contentAlignment = Alignment.Center) {
            Text("${date.dayOfMonth}", color = if (selected) Background else PrimaryText, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        }
        Row(Modifier.height(14.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            types.take(3).forEach { type -> Icon(activityIcon(type), null, Modifier.size(10.dp), tint = SecondaryText) }
            if (hasWeight) Icon(Icons.Default.MonitorWeight, null, Modifier.size(10.dp), tint = SecondaryText)
        }
    }
}

@Composable
private fun SessionRow(item: SessionWithExercises, onClick: () -> Unit, onDelete: () -> Unit) {
    val s = item.session
    val detail = when (s.type) {
        ActivityType.GYM -> "${item.exercises.size} exercises · ${item.exercises.sumOf { it.sets }} sets"
        ActivityType.RUN, ActivityType.BIKE -> "${Metrics.duration(s.durationSeconds ?: 0)}  ·  ${Metrics.km(s.distanceMeters ?: 0)} km"
        else -> "Recorded"
    }
    Surface(color = SurfaceColor, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clickable(onClick = onClick).padding(start = 14.dp, top = 13.dp, bottom = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(activityIcon(s.type), null, tint = SecondaryText); Spacer(Modifier.width(14.dp))
                Column { Text(activityName(s.type), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium); Text(detail, style = MaterialTheme.typography.bodySmall, color = SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete ${activityName(s.type)} session", tint = MutedText) }
        }
    }
}

@Composable
fun WeightDialog(weight: WeightEntity?, onDismiss: () -> Unit, onSave: (Long) -> Unit, onDelete: () -> Unit) {
    var input by remember(weight) { mutableStateOf(weight?.let { Metrics.kg(it.grams) } ?: "") }
    val grams = Metrics.weightGrams(input)
    AlertDialog(onDismissRequest = onDismiss, containerColor = SurfaceColor, title = { Text("Weight") }, text = {
        OutlinedTextField(value = input, onValueChange = { input = it }, singleLine = true, label = { Text("kg") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth().testTag("weight_input"))
    }, confirmButton = { TextButton(enabled = grams != null, onClick = { grams?.let(onSave) }) { Text("Save") } },
        dismissButton = {
            Row { if (weight != null) TextButton(onClick = onDelete) { Text("Delete") }; TextButton(onClick = onDismiss) { Text("Cancel") } }
        })
}
