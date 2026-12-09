package com.bernardotxr.gymassistant.ui

import android.net.Uri
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bernardotxr.gymassistant.GymViewModel
import com.bernardotxr.gymassistant.data.*
import java.time.LocalDate

private sealed interface Page {
    data object Calendar : Page
    data object Analysis : Page
    data class Gym(val date: LocalDate, val previous: SessionWithExercises?) : Page
    data class Cardio(val date: LocalDate, val previous: SessionWithExercises?) : Page
}

@Composable
fun GymAssistantApp(vm: GymViewModel = viewModel()) {
    GymTheme {
        val context = LocalContext.current
        val sessions by vm.sessions.collectAsStateWithLifecycle()
        val weights by vm.weights.collectAsStateWithLifecycle()
        val notice by vm.notice.collectAsStateWithLifecycle()
        var page: Page by remember { mutableStateOf(Page.Calendar) }
        var selectedDate by remember { mutableStateOf(LocalDate.now()) }
        var showSessionType by remember { mutableStateOf(false) }
        var showWeight by remember { mutableStateOf(false) }
        var showSettings by remember { mutableStateOf(false) }
        var confirmImport by remember { mutableStateOf(false) }
        var confirmDelete by remember { mutableStateOf<SessionWithExercises?>(null) }
        val snackbar = remember { SnackbarHostState() }
        val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? -> if (uri != null) vm.exportTo(uri) }
        val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? -> if (uri != null) vm.importFrom(uri) }
        LaunchedEffect(notice) { notice?.let { snackbar.showSnackbar(it); vm.clearNotice() } }
        BackHandler(enabled = page !is Page.Calendar) { page = Page.Calendar }
        Scaffold(
            containerColor = Background,
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                if (page is Page.Calendar || page is Page.Analysis) {
                    NavigationBar(containerColor = SurfaceColor, contentColor = PrimaryText, tonalElevation = 0.dp, modifier = Modifier.height(72.dp)) {
                        val colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryText, selectedTextColor = PrimaryText,
                            unselectedIconColor = MutedText, unselectedTextColor = MutedText, indicatorColor = SurfaceRaised)
                        NavigationBarItem(selected = page is Page.Calendar, onClick = { page = Page.Calendar }, icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Calendar") }, colors = colors)
                        NavigationBarItem(selected = page is Page.Analysis, onClick = { page = Page.Analysis }, icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Analysis") }, colors = colors)
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (val current = page) {
                    Page.Calendar -> CalendarScreen(selectedDate, sessions, weights,
                        onDateSelected = { selectedDate = it }, onAddSession = { showSessionType = true }, onWeight = { showWeight = true },
                        onSession = { item -> when (item.session.type) {
                            ActivityType.GYM -> page = Page.Gym(selectedDate, item)
                            ActivityType.RUN, ActivityType.BIKE -> page = Page.Cardio(selectedDate, item)
                            else -> Unit
                        } }, onDeleteSession = { confirmDelete = it }, onSettings = { showSettings = true })
                    Page.Analysis -> AnalysisScreen(sessions, weights, onSettings = { showSettings = true })
                    is Page.Gym -> GymEditor(previous = current.previous, onBack = { page = Page.Calendar }, onSave = { selected ->
                        vm.saveGym(current.date, current.previous, selected); page = Page.Calendar
                    })
                    is Page.Cardio -> CardioEditor(previous = current.previous, onBack = { page = Page.Calendar }, onSave = { type, seconds, meters ->
                        vm.saveCardio(current.date, current.previous, type, seconds, meters); page = Page.Calendar
                    })
                }
            }
        }
        if (showSessionType) {
            AlertDialog(onDismissRequest = { showSessionType = false }, containerColor = SurfaceColor,
                title = { Text("Add session") }, text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChoiceRow(Icons.Default.FitnessCenter, "Gym") { showSessionType = false; page = Page.Gym(selectedDate, null) }
                        ChoiceRow(Icons.Default.DirectionsRun, "Cardio") { showSessionType = false; page = Page.Cardio(selectedDate, null) }
                        ChoiceRow(Icons.Default.SportsVolleyball, "Volleyball") { showSessionType = false; vm.saveVolley(selectedDate) }
                    }
                }, confirmButton = { TextButton(onClick = { showSessionType = false }) { Text("Cancel") } })
        }
        if (showWeight) {
            val weight = weights.find { it.date == selectedDate.toString() }
            WeightDialog(weight, onDismiss = { showWeight = false }, onSave = { grams -> vm.saveWeight(selectedDate, grams); showWeight = false },
                onDelete = { vm.deleteWeight(selectedDate); showWeight = false })
        }
        confirmDelete?.let { item ->
            AlertDialog(onDismissRequest = { confirmDelete = null }, containerColor = SurfaceColor, title = { Text("Delete session?") },
                text = { Text("This entry will be removed.", color = SecondaryText) },
                confirmButton = { TextButton(onClick = { vm.deleteSession(item.session.id); confirmDelete = null }) { Text("Delete") } },
                dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Cancel") } })
        }
        if (showSettings) {
            AlertDialog(onDismissRequest = { showSettings = false }, containerColor = SurfaceColor, title = { Text("Settings") }, text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceRow(Icons.Default.FileDownload, "Export backup") { showSettings = false; export.launch("Gym-Assistant-backup.json") }
                    ChoiceRow(Icons.Default.FileUpload, "Import backup") { showSettings = false; confirmImport = true }
                    Spacer(Modifier.height(8.dp))
                    Text("Illustrations: Everkinetic and Bryl Lim, CC BY-SA 4.0.", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://creativecommons.org/licenses/by-sa/4.0/")))
                    }) { Text("Illustration license ↗", style = MaterialTheme.typography.bodySmall) }
                }
            }, confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Close") } })
        }
        if (confirmImport) {
            AlertDialog(onDismissRequest = { confirmImport = false }, containerColor = SurfaceColor, title = { Text("Import backup?") },
                text = { Text("The backup will replace the entries currently on this phone.", color = SecondaryText) },
                confirmButton = { TextButton(onClick = { confirmImport = false; open.launch(arrayOf("application/json", "text/*")) }) { Text("Choose file") } },
                dismissButton = { TextButton(onClick = { confirmImport = false }) { Text("Cancel") } })
        }
    }
}

@Composable
fun ChoiceRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = SurfaceRaised, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 13.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, contentDescription = null); Text(label, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
