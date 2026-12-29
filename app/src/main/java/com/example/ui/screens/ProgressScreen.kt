package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.firebase.UiState
import com.example.data.model.BodyMeasurement
import com.example.data.model.DailyStat
import com.example.data.model.PersonalRecord
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutStatus
import com.example.ui.FitnessViewModel
import com.example.ui.glass.GlassCard
import com.example.ui.glass.GlassGradientButton
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.MetricMediumStyle
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusMissed
import com.example.ui.theme.StatusNone
import com.example.ui.theme.StatusPartial
import com.example.ui.theme.StatusRest
import com.example.util.DateUtils
import java.io.File
import java.util.Calendar

@Composable
fun ProgressScreen(
    viewModel: FitnessViewModel,
    onEditWorkoutHistory: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    var subTab by remember { mutableIntStateOf(0) } // 0 Calendar, 1 Analytics, 2 Body & Recovery
    val tabs = listOf("Calendar", "Analytics", "Body & Recovery")

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val workoutLogsState by viewModel.workoutLogsState.collectAsStateWithLifecycle()
    val foodLogsState by viewModel.foodLogsState.collectAsStateWithLifecycle()
    val dailyStatsState by viewModel.dailyStatsState.collectAsStateWithLifecycle()
    val measurementsState by viewModel.measurementsState.collectAsStateWithLifecycle()
    val prsState by viewModel.prsState.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data ?: viewModel.currentProfile
    val logs = (workoutLogsState as? UiState.Success)?.data.orEmpty()
    val foods = (foodLogsState as? UiState.Success)?.data.orEmpty()
    val stats = (dailyStatsState as? UiState.Success)?.data.orEmpty()
    val measurements = (measurementsState as? UiState.Success)?.data.orEmpty()
    val prs = (prsState as? UiState.Success)?.data.orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            Text("TRANSFORMATION & HISTORY", style = MaterialTheme.typography.labelSmall, color = tokens.accentCyan)
            Text("Progress", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
            Spacer(Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, label ->
                        val active = idx == subTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (active) Brush.linearGradient(listOf(ElectricBlue.copy(0.65f), EmeraldGlow.copy(0.55f)))
                                    else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .testTag("progress_tab_$idx")
                                .clickable { subTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else tokens.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        when (subTab) {
            0 -> CalendarSubView(
                logs = logs,
                selectedDateKey = selectedDateKey,
                weightUnit = profile.weightUnit,
                onSelectDate = { viewModel.selectDate(it) },
                onMarkStatus = { key, status -> viewModel.markDateStatus(key, status, viewModel.routineForDate(key)) },
                onEditWorkout = { log ->
                    viewModel.openHistoricalWorkout(log)
                    onEditWorkoutHistory()
                },
                onStartHistorical = { key ->
                    val r = viewModel.routineForDate(key)
                    if (r != null) {
                        viewModel.startWorkout(r, key)
                        onEditWorkoutHistory()
                    }
                }
            )
            1 -> AnalyticsSubView(
                logs = logs,
                foods = foods.map { it.dateKey to it },
                prs = prs,
                weightUnit = profile.weightUnit,
                viewModel = viewModel
            )
            else -> BodyAndRecoverySubView(
                measurements = measurements,
                todayStat = stats.firstOrNull { it.dateKey == DateUtils.todayKey() } ?: DailyStat(dateKey = DateUtils.todayKey()),
                weightUnit = profile.weightUnit,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun CalendarSubView(
    logs: List<WorkoutLog>,
    selectedDateKey: String,
    weightUnit: String,
    onSelectDate: (String) -> Unit,
    onMarkStatus: (String, WorkoutStatus) -> Unit,
    onEditWorkout: (WorkoutLog) -> Unit,
    onStartHistorical: (String) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val cal = remember { Calendar.getInstance() }
    var viewYear by remember { mutableIntStateOf(cal.get(Calendar.YEAR)) }
    var viewMonth by remember { mutableIntStateOf(cal.get(Calendar.MONTH)) }
    val todayKey = DateUtils.todayKey()
    val logsByDate = remember(logs) { logs.associateBy { it.dateKey } }
    val cells = remember(viewYear, viewMonth) { DateUtils.buildMonthGrid(viewYear, viewMonth) }
    val selectedLog = logsByDate[selectedDateKey]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (viewMonth == 0) { viewMonth = 11; viewYear -= 1 } else viewMonth -= 1
                        }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month", tint = tokens.textPrimary)
                        }
                        Text(
                            text = DateUtils.formatMonthYear(viewYear, viewMonth),
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.textPrimary
                        )
                        IconButton(onClick = {
                            if (viewMonth == 11) { viewMonth = 0; viewYear += 1 } else viewMonth += 1
                        }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month", tint = tokens.textPrimary)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                            Text(
                                text = d,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textTertiary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))

                    cells.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { key ->
                                if (key == null) {
                                    Spacer(Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val log = logsByDate[key]
                                    val statusColor = when {
                                        log?.status == WorkoutStatus.COMPLETED.name -> StatusCompleted
                                        log?.status == WorkoutStatus.PARTIAL.name -> StatusPartial
                                        log?.status == WorkoutStatus.MISSED.name -> StatusMissed
                                        log?.status == WorkoutStatus.REST.name -> StatusRest
                                        DateUtils.splitDayNumberFor(key) == 7 && key <= todayKey -> StatusRest.copy(alpha = 0.5f)
                                        else -> StatusNone
                                    }
                                    val isSelected = key == selectedDateKey
                                    val dayNum = key.takeLast(2).trimStart('0')
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(statusColor.copy(alpha = if (isSelected) 0.36f else 0.16f))
                                            .border(
                                                width = if (isSelected) 1.5.dp else 0.7.dp,
                                                color = if (isSelected) Color.White else statusColor.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSelectDate(key) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum,
                                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                                color = tokens.textPrimary
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(statusColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot(StatusCompleted, "Done")
                        LegendDot(StatusPartial, "Partial")
                        LegendDot(StatusMissed, "Missed")
                        LegendDot(StatusRest, "Rest")
                        LegendDot(StatusNone, "None")
                    }
                }
            }
        }

        // Selected Day Detail Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(DateUtils.formatHeaderDate(selectedDateKey), style = MaterialTheme.typography.labelSmall, color = tokens.accentCyan)
                            Text(
                                text = selectedLog?.routineName ?: "No workout recorded",
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.textPrimary
                            )
                        }
                        if (selectedLog != null) {
                            IconButton(onClick = { onEditWorkout(selectedLog) }) {
                                Icon(Icons.Filled.Edit, "Edit historical workout", tint = tokens.accentCyan)
                            }
                        }
                    }

                    if (selectedLog != null) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Status: ${selectedLog.status}", style = MaterialTheme.typography.labelMedium, color = EmeraldGlow)
                            Text("Duration: ${DateUtils.formatDuration(selectedLog.durationSec)}", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                            Text("Est: ${selectedLog.activeCaloriesEst.toInt()} kcal", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Volume: ${DateUtils.formatWeight(selectedLog.totalVolumeKg, weightUnit)} • Sets: ${selectedLog.completedSets}/${selectedLog.totalSets}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        selectedLog.parsedExercises().forEach { ex ->
                            val doneSets = ex.sets.filter { it.completed }
                            Text(
                                text = "• ${ex.name}: ${
                                    if (doneSets.isEmpty()) "0 sets completed"
                                    else doneSets.joinToString(", ") { "${DateUtils.formatWeight(it.weightKg, weightUnit)}×${it.reps}" }
                                }",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.height(10.dp))
                        GlassGradientButton(
                            text = "Log Workout for This Date",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onStartHistorical(selectedDateKey) }
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StatusRest.copy(0.2f))
                                    .clickable { onMarkStatus(selectedDateKey, WorkoutStatus.REST) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Mark Rest", style = MaterialTheme.typography.labelMedium, color = StatusRest)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StatusMissed.copy(0.2f))
                                    .clickable { onMarkStatus(selectedDateKey, WorkoutStatus.MISSED) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Mark Missed", style = MaterialTheme.typography.labelMedium, color = StatusMissed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsSubView(
    logs: List<WorkoutLog>,
    foods: List<Pair<String, com.example.data.model.FoodEntry>>,
    prs: List<PersonalRecord>,
    weightUnit: String,
    viewModel: FitnessViewModel
) {
    val tokens = LocalGlassTokens.current
    var rangeMode by remember { mutableIntStateOf(1) } // 0 Daily/7d, 1 Weekly/30d, 2 Monthly/90d
    val exerciseNames = remember(logs) {
        logs.flatMap { it.parsedExercises().map { ex -> ex.name } }.distinct().sorted()
    }
    var selectedExercise by remember(exerciseNames) {
        mutableStateOf(exerciseNames.firstOrNull() ?: "Flat Bench Press")
    }
    var showExMenu by remember { mutableStateOf(false) }

    val daysCount = when (rangeMode) { 0 -> 7; 1 -> 30; else -> 90 }
    val cutoffKey = DateUtils.lastNDays(daysCount).first().first
    val periodLogs = logs.filter { it.dateKey >= cutoffKey }
    val totalVolume = periodLogs.sumOf { it.totalVolumeKg }
    val workoutsDone = periodLogs.count { it.status == WorkoutStatus.COMPLETED.name || it.status == WorkoutStatus.PARTIAL.name }
    val avgCalories = foods.filter { it.first >= cutoffKey }
        .groupBy { it.first }
        .values
        .map { list -> list.sumOf { it.second.calories } }
        .takeIf { it.isNotEmpty() }?.average() ?: 0.0

    val muscleCounts = remember(periodLogs) {
        val map = mutableMapOf<String, Int>()
        periodLogs.forEach { log ->
            log.parsedExercises().forEach { ex ->
                val done = ex.sets.count { it.completed }
                if (done > 0) map[ex.muscleGroup] = (map[ex.muscleGroup] ?: 0) + done
            }
        }
        map.entries.sortedByDescending { it.value }.take(6)
    }

    val exHistory = remember(selectedExercise, logs) { viewModel.exerciseHistory(selectedExercise) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("7 Days", "30 Days", "90 Days").forEachIndexed { idx, label ->
                    val active = idx == rangeMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) SkyBlue.copy(0.3f) else Color.White.copy(0.08f))
                            .clickable { rangeMode = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else tokens.textSecondary)
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Workouts", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        Text("$workoutsDone", style = MetricMediumStyle, color = tokens.textPrimary)
                    }
                    Column {
                        Text("Total Volume", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        Text(DateUtils.formatWeight(totalVolume, weightUnit), style = MetricMediumStyle, color = CyanGlow)
                    }
                    Column {
                        Text("Avg kcal/day", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        Text("${avgCalories.toInt()}", style = MetricMediumStyle, color = EmeraldGlow)
                    }
                }
            }
        }

        // Exercise Progression Line Chart
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Strength Progression", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        Box {
                            Text(
                                text = "$selectedExercise ▾",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanGlow,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SkyBlue.copy(0.18f))
                                    .clickable { showExMenu = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                            DropdownMenu(expanded = showExMenu, onDismissRequest = { showExMenu = false }) {
                                (exerciseNames.ifEmpty { listOf("Flat Bench Press") }).forEach { ex ->
                                    DropdownMenuItem(text = { Text(ex) }, onClick = { selectedExercise = ex; showExMenu = false })
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (exHistory.isEmpty()) {
                        Text(
                            "Complete sets of $selectedExercise to plot your real progression curve.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    } else {
                        SimpleLineChart(
                            values = exHistory.map { it.maxWeightKg.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(130.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(DateUtils.formatShortDate(exHistory.first().dateKey), style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            Text("Peak: ${DateUtils.formatWeight(exHistory.maxOf { it.maxWeightKg }, weightUnit)}", style = MaterialTheme.typography.labelSmall, color = EmeraldGlow)
                            Text(DateUtils.formatShortDate(exHistory.last().dateKey), style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                        }
                    }
                }
            }
        }

        // Muscle Group Frequency Bars
        if (muscleCounts.isNotEmpty()) {
            item {
                val maxSet = muscleCounts.maxOf { it.value }.coerceAtLeast(1)
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Muscle Group Sets", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        muscleCounts.forEach { (muscle, count) ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(muscle, style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary, modifier = Modifier.width(86.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(0.08f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(count.toFloat() / maxSet.toFloat())
                                            .height(10.dp)
                                            .clip(CircleShape)
                                            .background(Brush.horizontalGradient(listOf(ElectricBlue, CyanGlow, EmeraldGlow)))
                                    )
                                }
                                Text("$count", style = MaterialTheme.typography.labelSmall, color = tokens.textPrimary, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                            }
                        }
                    }
                }
            }
        }

        // Personal Records Wall
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.EmojiEvents, null, tint = EmeraldGlow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Personal Records", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    }
                    if (prs.isEmpty()) {
                        Text("Log weighted sets to unlock automatic PR tracking.", style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                    } else {
                        prs.forEach { pr ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(pr.exerciseName, style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
                                    Text("Est. 1RM ${DateUtils.formatWeight(pr.estimated1RmKg, weightUnit)} • ${pr.dateKey}", style = MaterialTheme.typography.bodySmall, color = tokens.textTertiary)
                                }
                                Text(
                                    "${DateUtils.formatWeight(pr.bestWeightKg, weightUnit)} × ${pr.bestReps}",
                                    style = MetricMediumStyle.copy(fontSize = 14.sp),
                                    color = EmeraldGlow
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyAndRecoverySubView(
    measurements: List<BodyMeasurement>,
    todayStat: DailyStat,
    weightUnit: String,
    viewModel: FitnessViewModel
) {
    val tokens = LocalGlassTokens.current
    val todayKey = DateUtils.todayKey()
    val latest = measurements.lastOrNull()

    var weightIn by remember(latest?.weightKg) { mutableStateOf(latest?.weightKg?.takeIf { it > 0 }?.toString() ?: "") }
    var bfIn by remember { mutableStateOf(latest?.bodyFatPct?.takeIf { it > 0 }?.toString() ?: "") }
    var chestIn by remember { mutableStateOf("") }
    var waistIn by remember { mutableStateOf("") }
    var armsIn by remember { mutableStateOf("") }
    var forearmsIn by remember { mutableStateOf("") }
    var shouldersIn by remember { mutableStateOf("") }
    var thighsIn by remember { mutableStateOf("") }
    var calvesIn by remember { mutableStateOf("") }

    var sleepIn by remember(todayStat.sleepHours) { mutableStateOf(todayStat.sleepHours.takeIf { it > 0 }?.toString() ?: "7.5") }
    var fatigue by remember(todayStat.fatigueRating) { mutableStateOf(todayStat.fatigueRating.toFloat().coerceIn(0f, 5f)) }
    var soreness by remember(todayStat.sorenessRating) { mutableStateOf(todayStat.sorenessRating.toFloat().coerceIn(0f, 5f)) }
    var restingHrIn by remember(todayStat.restingHrBpm) { mutableStateOf(todayStat.restingHrBpm.takeIf { it > 0 }?.toString() ?: "") }
    var hrvIn by remember(todayStat.hrvMs) { mutableStateOf(todayStat.hrvMs.takeIf { it > 0 }?.toString() ?: "") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.saveProgressPhoto(uri, todayKey)
        }
    }

    val recoveryInsight = when {
        (sleepIn.toDoubleOrNull() ?: 7.0) < 6.0 || fatigue >= 4f ->
            "Logged sleep is low or fatigue is elevated. Consider lighter volume or prioritizing rest today."
        soreness >= 4f ->
            "High muscle soreness noted. Focus on mobility, hydration, and targeting fresh muscle groups."
        else ->
            "Recovery signals look steady based on your entries. Stay consistent with protein and sleep."
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bodyweight Trend
        if (measurements.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Column {
                        Text("Bodyweight Trend", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        SimpleLineChart(
                            values = measurements.map { it.weightKg.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(110.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(DateUtils.formatShortDate(measurements.first().dateKey), style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary)
                            Text("Latest: ${DateUtils.formatWeight(measurements.last().weightKg, weightUnit)}", style = MaterialTheme.typography.labelSmall, color = CyanGlow)
                        }
                    }
                }
            }
        }

        // Body Measurements Entry + Photo Picker
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.MonitorWeight, null, tint = CyanGlow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Body Measurements", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MeasureField("Weight (kg)", weightIn, { weightIn = it }, Modifier.weight(1f))
                        MeasureField("Body Fat %", bfIn, { bfIn = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MeasureField("Chest (cm)", chestIn, { chestIn = it }, Modifier.weight(1f))
                        MeasureField("Waist (cm)", waistIn, { waistIn = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MeasureField("Arms (cm)", armsIn, { armsIn = it }, Modifier.weight(1f))
                        MeasureField("Forearms", forearmsIn, { forearmsIn = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MeasureField("Shoulders", shouldersIn, { shouldersIn = it }, Modifier.weight(1f))
                        MeasureField("Thighs", thighsIn, { thighsIn = it }, Modifier.weight(1f))
                        MeasureField("Calves", calvesIn, { calvesIn = it }, Modifier.weight(1f))
                    }
                    GlassGradientButton(
                        text = "Save Today's Measurements",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            viewModel.saveMeasurement(
                                BodyMeasurement(
                                    dateKey = todayKey,
                                    weightKg = weightIn.toDoubleOrNull() ?: latest?.weightKg ?: 75.0,
                                    bodyFatPct = bfIn.toDoubleOrNull() ?: 0.0,
                                    chestCm = chestIn.toDoubleOrNull() ?: 0.0,
                                    waistCm = waistIn.toDoubleOrNull() ?: 0.0,
                                    armsCm = armsIn.toDoubleOrNull() ?: 0.0,
                                    forearmsCm = forearmsIn.toDoubleOrNull() ?: 0.0,
                                    shouldersCm = shouldersIn.toDoubleOrNull() ?: 0.0,
                                    thighsCm = thighsIn.toDoubleOrNull() ?: 0.0,
                                    calvesCm = calvesIn.toDoubleOrNull() ?: 0.0,
                                    photoPath = latest?.photoPath ?: ""
                                )
                            )
                        }
                    )

                    // Private Progress Photo Picker (zero storage permission)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(0.08f))
                            .clickable {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .minimumInteractiveComponentSize()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.AddAPhoto, null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add Private Progress Photo", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    }

                    val photoFile = latest?.photoPath?.takeIf { it.isNotBlank() }?.let { File(it) }
                    if (photoFile != null && photoFile.exists()) {
                        AsyncImage(
                            model = photoFile,
                            contentDescription = "Latest private progress photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                }
            }
        }

        // Rest & Recovery Dashboard
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentTint = SkyBlue, contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Bedtime, null, tint = CyanGlow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Rest & Recovery", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MeasureField("Sleep (hrs)", sleepIn, { sleepIn = it }, Modifier.weight(1f))
                        MeasureField("RHR (bpm)", restingHrIn, { restingHrIn = it }, Modifier.weight(1f))
                        MeasureField("HRV (ms)", hrvIn, { hrvIn = it }, Modifier.weight(1f))
                    }
                    Text("Fatigue: ${fatigue.toInt()} / 5", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                    Slider(value = fatigue, onValueChange = { fatigue = it }, valueRange = 0f..5f, steps = 4)
                    Text("Muscle Soreness: ${soreness.toInt()} / 5", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                    Slider(value = soreness, onValueChange = { soreness = it }, valueRange = 0f..5f, steps = 4)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldGlow.copy(alpha = 0.14f))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.FavoriteBorder, null, tint = EmeraldGlow, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$recoveryInsight (General wellness guidance, not medical advice.)",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textPrimary
                            )
                        }
                    }

                    GlassGradientButton(
                        text = "Save Recovery Check-in",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            viewModel.updateDailyRecovery(
                                dateKey = todayKey,
                                sleepHours = sleepIn.toDoubleOrNull() ?: 0.0,
                                fatigue = fatigue.toLong(),
                                soreness = soreness.toLong(),
                                restingHr = restingHrIn.toLongOrNull() ?: 0L,
                                hrvMs = hrvIn.toLongOrNull() ?: 0L
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleLineChart(values: List<Float>, modifier: Modifier = Modifier) {
    val tokens = LocalGlassTokens.current
    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas
        val minVal = values.minOrNull() ?: 0f
        val maxVal = values.maxOrNull() ?: 1f
        val range = (maxVal - minVal).coerceAtLeast(1f)
        val pad = 16f
        val usableW = size.width - pad * 2
        val usableH = size.height - pad * 2
        val step = if (values.size > 1) usableW / (values.size - 1) else 0f

        val path = Path()
        val points = values.mapIndexed { idx, v ->
            val x = if (values.size == 1) size.width / 2f else pad + idx * step
            val y = pad + usableH * (1f - (v - minVal) / range)
            Offset(x, y)
        }
        points.forEachIndexed { idx, pt ->
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        if (points.size > 1) {
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(listOf(ElectricBlue, CyanGlow, EmeraldGlow)),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
        }
        points.forEach { pt ->
            drawCircle(color = tokens.background, radius = 9f, center = pt)
            drawCircle(color = CyanGlow, radius = 6f, center = pt)
        }
    }
}

@Composable
private fun MeasureField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val tokens = LocalGlassTokens.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
    }
}
