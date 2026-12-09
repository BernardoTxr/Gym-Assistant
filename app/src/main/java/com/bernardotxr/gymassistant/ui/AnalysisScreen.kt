package com.bernardotxr.gymassistant.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bernardotxr.gymassistant.data.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.max

private data class ChartPoint(val date: LocalDate, val value: Double)
private enum class Period(val label: String) { MONTH("1M"), THREE_MONTHS("3M"), YEAR("1Y"), ALL("ALL") }
private fun Period.start(today: LocalDate): LocalDate = when (this) {
    Period.MONTH -> today.minusMonths(1)
    Period.THREE_MONTHS -> today.minusMonths(3)
    Period.YEAR -> today.minusYears(1)
    Period.ALL -> LocalDate.of(1900, 1, 1)
}

@Composable
fun AnalysisScreen(sessions: List<SessionWithExercises>, weights: List<WeightEntity>, onSettings: () -> Unit) {
    var page by remember { mutableStateOf("Weight") }
    var period by remember { mutableStateOf(Period.THREE_MONTHS) }
    val since = period.start(LocalDate.now()).toString()
    val until = LocalDate.now().toString()
    val filteredSessions = remember(sessions, since, until) { sessions.filter { it.session.date >= since && it.session.date <= until } }
    val filteredWeights = remember(weights, since, until) { weights.filter { it.date >= since && it.date <= until }.sortedBy { it.date } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 24.dp)) {
        AppHeader("Analysis", onSettings)
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Weight", "Cardio", "Gym").forEach { label ->
                val selected = page == label
                Surface(onClick = { page = label }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f),
                    color = if (selected) PrimaryText else SurfaceColor, contentColor = if (selected) Background else SecondaryText) {
                    Box(Modifier.padding(vertical = 11.dp), contentAlignment = Alignment.Center) { Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Period.entries.forEach { option ->
                Surface(onClick = { period = option }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f),
                    color = if (option == period) SurfaceRaised else Background, contentColor = if (option == period) PrimaryText else MutedText) {
                    Box(Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) { Text(option.label, style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        when (page) {
            "Weight" -> WeightAnalysis(filteredWeights)
            "Cardio" -> CardioAnalysis(filteredSessions)
            else -> GymAnalysis(filteredSessions)
        }
        Spacer(Modifier.height(20.dp))
        ActivitySummary(filteredSessions)
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String? = null) {
    Column { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold); if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SecondaryText) }
}

@Composable
private fun WeightAnalysis(weights: List<WeightEntity>) {
    SectionTitle("Weight", "kg")
    Spacer(Modifier.height(12.dp))
    if (weights.isEmpty()) { EmptyChart("No weight measurements yet"); return }
    val latest = weights.last()
    val delta = (latest.grams - weights.first().grams) / 1000.0
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard("LATEST", "${Metrics.kg(latest.grams)} kg", Modifier.weight(1f))
        StatCard("CHANGE", if (weights.size > 1) String.format(Locale.US, "%+.1f kg", delta) else "—", Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    LineChart(weights.map { ChartPoint(LocalDate.parse(it.date), it.grams / 1000.0) }, "kg")
}

@Composable
private fun CardioAnalysis(sessions: List<SessionWithExercises>) {
    var type by remember { mutableStateOf(ActivityType.RUN) }
    var metric by remember { mutableStateOf("Pace") }
    val entries = sessions.filter { it.session.type == type }.sortedWith(compareBy({ it.session.date }, { it.session.createdAt }))
    SectionTitle("Cardio")
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(ActivityType.RUN, ActivityType.BIKE).forEach { item ->
            FilterChip(selected = type == item, onClick = { type = item }, label = { Text(activityName(item)) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryText, selectedLabelColor = Background), border = null)
        }
    }
    if (entries.isEmpty()) { Spacer(Modifier.height(8.dp)); EmptyChart("No ${activityName(type).lowercase()} sessions yet"); return }
    val totalMeters = entries.sumOf { it.session.distanceMeters ?: 0L }
    val totalSeconds = entries.sumOf { it.session.durationSeconds ?: 0L }
    Spacer(Modifier.height(4.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard("DISTANCE", "${Metrics.km(totalMeters)} km", Modifier.weight(1f))
        StatCard("TIME", Metrics.duration(totalSeconds), Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard("AVG PACE", "${Metrics.pace(totalSeconds, totalMeters)} /km", Modifier.weight(1f))
        StatCard(if (type == ActivityType.BIKE) "AVG SPEED" else "SESSIONS", if (type == ActivityType.BIKE) "${Metrics.speed(totalSeconds, totalMeters)} km/h" else "${entries.size}", Modifier.weight(1f))
    }
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Pace", "Time", "Distance").forEach { choice ->
            FilterChip(selected = metric == choice, onClick = { metric = choice }, label = { Text(choice) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryText, selectedLabelColor = Background), border = null)
        }
    }
    val points = entries.mapNotNull { item ->
        val s = item.session; val sec = s.durationSeconds ?: return@mapNotNull null; val meters = s.distanceMeters ?: return@mapNotNull null
        if (sec <= 0 || meters <= 0) return@mapNotNull null
        val value = when (metric) { "Pace" -> sec.toDouble() * 1000 / meters; "Time" -> sec.toDouble() / 60; else -> meters.toDouble() / 1000 }
        ChartPoint(LocalDate.parse(s.date), value)
    }
    LineChart(points, if (metric == "Pace") "pace" else if (metric == "Time") "min" else "km")
    Spacer(Modifier.height(18.dp))
    SectionTitle("Sessions")
    Spacer(Modifier.height(10.dp))
    entries.asReversed().take(20).forEach { item ->
        val s = item.session
        Surface(color = SurfaceColor, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp)) {
            Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text(LocalDate.parse(s.date).format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))); Text("${Metrics.duration(s.durationSeconds ?: 0)}  ·  ${Metrics.km(s.distanceMeters ?: 0)} km", color = SecondaryText, style = MaterialTheme.typography.bodySmall) }
                Text("${Metrics.pace(s.durationSeconds ?: 0, s.distanceMeters ?: 0)} /km", color = SecondaryText, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun GymAnalysis(sessions: List<SessionWithExercises>) {
    val gym = sessions.filter { it.session.type == ActivityType.GYM }
    val sets = gym.flatMap { it.exercises }.groupingBy { it.primaryMuscle }.fold(0) { total, x -> total + x.sets }.toList().sortedByDescending { it.second }
    SectionTitle("Muscle groups", "Sets by primary muscle")
    Spacer(Modifier.height(12.dp))
    if (sets.isEmpty()) { EmptyChart("No gym sessions yet"); return }
    Surface(color = SurfaceColor, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            val maxSets = sets.maxOf { it.second }.coerceAtLeast(1)
            sets.forEach { (name, count) ->
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(name); Text("$count", color = SecondaryText) }
                    Spacer(Modifier.height(7.dp))
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Border)) {
                        Box(Modifier.fillMaxWidth(count.toFloat() / maxSets).height(6.dp).clip(CircleShape).background(PrimaryText))
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivitySummary(sessions: List<SessionWithExercises>) {
    SectionTitle("Activity")
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Gym" to sessions.count { it.session.type == ActivityType.GYM },
            "Cardio" to sessions.count { it.session.type == ActivityType.RUN || it.session.type == ActivityType.BIKE },
            "Volley" to sessions.count { it.session.type == ActivityType.VOLLEY }).forEach { (name, count) ->
            StatCard(name.uppercase(Locale.US), "$count", Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = SurfaceColor, shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(Modifier.padding(14.dp)) { Text(label, color = SecondaryText, style = MaterialTheme.typography.labelSmall, maxLines = 1); Spacer(Modifier.height(6.dp)); Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1) }
    }
}

@Composable
private fun EmptyChart(text: String) {
    Surface(color = SurfaceColor, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.height(145.dp), contentAlignment = Alignment.Center) { Text(text, color = MutedText, style = MaterialTheme.typography.bodyMedium) }
    }
}

private fun chartValue(value: Double, unit: String): String = when (unit) {
    "pace" -> Metrics.pace(value.toLong(), 1000) + " /km"
    else -> String.format(Locale.US, "%.1f %s", value, unit)
}

@Composable
private fun LineChart(points: List<ChartPoint>, unit: String) {
    if (points.isEmpty()) { EmptyChart("No data yet"); return }
    val minY = points.minOf { it.value }; val maxY = points.maxOf { it.value }
    val spread = (maxY - minY).takeIf { it > 0 } ?: max(1.0, maxY * 0.05)
    val low = minY - spread * 0.15; val high = maxY + spread * 0.15
    val first = points.minOf { it.date }; val last = points.maxOf { it.date }
    val days = ChronoUnit.DAYS.between(first, last).coerceAtLeast(1)
    Surface(color = SurfaceColor, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(chartValue(maxY, unit), color = SecondaryText, style = MaterialTheme.typography.labelSmall)
                Text(chartValue(minY, unit), color = MutedText, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(14.dp))
            val description = "${points.size} measurements from $first to $last, minimum ${chartValue(minY, unit)}, maximum ${chartValue(maxY, unit)}"
            Canvas(Modifier.fillMaxWidth().height(150.dp).semantics { contentDescription = description }) {
                val padding = 6.dp.toPx()
                val w = size.width - padding * 2; val h = size.height - padding * 2
                repeat(3) { row -> val y = padding + h * row / 2f; drawLine(Border, Offset(padding, y), Offset(padding + w, y), strokeWidth = 1.dp.toPx()) }
                val coords = points.map { point ->
                    val x = if (first == last) size.width / 2 else padding + w * (ChronoUnit.DAYS.between(first, point.date).toFloat() / days)
                    val y = padding + h * (1f - ((point.value - low) / (high - low)).toFloat())
                    Offset(x, y)
                }
                coords.zipWithNext().forEach { (a, b) -> drawLine(PrimaryText, a, b, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round) }
                coords.forEach { drawCircle(PrimaryText, radius = 3.5.dp.toPx(), center = it) }
            }
            Spacer(Modifier.height(10.dp))
            val formatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(first.format(formatter), color = MutedText, style = MaterialTheme.typography.labelSmall)
                if (first != last) Text(last.format(formatter), color = MutedText, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
