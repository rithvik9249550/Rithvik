package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.UiState
import com.example.data.model.WorkoutRoutine
import com.example.ui.FitnessViewModel
import com.example.ui.glass.GlassCard
import com.example.ui.glass.GlassGradientButton
import com.example.ui.glass.GlassMacroBar
import com.example.ui.glass.GlassProgressRing
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LocalGlassLight
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.MetricMediumStyle
import com.example.ui.theme.MintBright
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusPartial
import com.example.util.DateUtils

@Composable
fun TodayScreen(
    viewModel: FitnessViewModel,
    onNavigateToWorkout: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToProgress: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val glassLight = LocalGlassLight.current
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val routinesState by viewModel.routinesState.collectAsStateWithLifecycle()
    val workoutLogsState by viewModel.workoutLogsState.collectAsStateWithLifecycle()
    val foodLogsState by viewModel.foodLogsState.collectAsStateWithLifecycle()
    val activityLogsState by viewModel.activityLogsState.collectAsStateWithLifecycle()
    val dailyStatsState by viewModel.dailyStatsState.collectAsStateWithLifecycle()
    val prsState by viewModel.prsState.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()

    val todayKey = DateUtils.todayKey()
    val profile = (profileState as? UiState.Success)?.data ?: viewModel.currentProfile
    val routines = (routinesState as? UiState.Success)?.data.orEmpty()
    val logs = (workoutLogsState as? UiState.Success)?.data.orEmpty()
    val logsByDate = logs.associateBy { it.dateKey }
    val todayLog = logsByDate[todayKey]
    val todayFoods = (foodLogsState as? UiState.Success)?.data.orEmpty().filter { it.dateKey == todayKey }
    val todayActivities = (activityLogsState as? UiState.Success)?.data.orEmpty().filter { it.dateKey == todayKey }
    val todayStat = (dailyStatsState as? UiState.Success)?.data.orEmpty().firstOrNull { it.dateKey == todayKey }
    val prs = (prsState as? UiState.Success)?.data.orEmpty()

    val todayRoutine: WorkoutRoutine? = routines.firstOrNull {
        it.dayNumber == DateUtils.splitDayNumberFor(todayKey).toLong()
    } ?: routines.firstOrNull()

    val consumedKcal = todayFoods.sumOf { it.calories }
    val proteinG = todayFoods.sumOf { it.proteinG }
    val carbsG = todayFoods.sumOf { it.carbsG }
    val fatG = todayFoods.sumOf { it.fatG }
    val workoutBurnEst = todayLog?.activeCaloriesEst ?: 0.0
    val activityBurnEst = todayActivities.sumOf { it.caloriesEst }
    val totalActiveBurnEst = workoutBurnEst + activityBurnEst
    val remainingKcal = (profile.dailyCaloriesTarget - consumedKcal).coerceAtLeast(0.0)
    val waterMl = todayStat?.waterMl ?: 0L
    val steps = todayStat?.steps ?: 0L
    val sleepHours = todayStat?.sleepHours ?: 0.0
    val streak = DateUtils.calculateStreak(logsByDate, todayKey)

    val workoutPct = when {
        activeSession?.dateKey == todayKey -> activeSession!!.completionFraction
        todayLog != null && todayLog.totalSets > 0 ->
            (todayLog.completedSets.toFloat() / todayLog.totalSets.toFloat()).coerceIn(0f, 1f)
        todayRoutine?.restDay == true -> 1f
        else -> 0f
    }
    val calPct = if (profile.dailyCaloriesTarget > 0) (consumedKcal / profile.dailyCaloriesTarget).toFloat().coerceIn(0f, 1f) else 0f
    val proteinPct = if (profile.proteinTargetG > 0) (proteinG / profile.proteinTargetG).toFloat().coerceIn(0f, 1f) else 0f
    val activityPct = if (profile.stepTarget > 0) (steps.toFloat() / profile.stepTarget.toFloat()).coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Greeting + Date + Gyro indicator
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateUtils.formatHeaderDate(todayKey).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.accentCyan
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${DateUtils.greetingForHour()}, ${profile.name.substringBefore(" ")}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = tokens.textPrimary
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = if (tokens.isDark) 0.08f else 0.55f))
                        .clickable { viewModel.restTimer.show() }
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (glassLight.isLiveSensor) Icons.Outlined.Sensors else Icons.Filled.Timer,
                        contentDescription = "Open rest timer",
                        tint = tokens.accentEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "$streak d streak",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textPrimary
                    )
                }
            }
        }

        // 4 Circular Liquid Glass Progress Rings
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 18.dp, horizontal = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    GlassProgressRing(
                        progress = workoutPct,
                        label = "Workout",
                        valueText = "${(workoutPct * 100).toInt()}%",
                        colors = listOf(ElectricBlue, CyanGlow)
                    )
                    GlassProgressRing(
                        progress = calPct,
                        label = "Calories",
                        valueText = "${consumedKcal.toInt()}",
                        colors = listOf(SkyBlue, EmeraldGlow)
                    )
                    GlassProgressRing(
                        progress = proteinPct,
                        label = "Protein",
                        valueText = "${proteinG.toInt()}g",
                        colors = listOf(CyanGlow, MintBright)
                    )
                    GlassProgressRing(
                        progress = activityPct,
                        label = "Activity",
                        valueText = "${(activityPct * 100).toInt()}%",
                        colors = listOf(EmeraldGlow, SkyBlue)
                    )
                }
            }
        }

        // Today's Workout Hero Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentTint = if (todayRoutine?.restDay == true) SkyBlue else ElectricBlue,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DAY ${todayRoutine?.dayNumber ?: DateUtils.splitDayNumberFor(todayKey)} SPLIT",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.accentCyan
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = todayRoutine?.name ?: "Loading Split...",
                                style = MaterialTheme.typography.headlineMedium,
                                color = tokens.textPrimary
                            )
                            Text(
                                text = todayRoutine?.focus ?: "Custom training routine",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(ElectricBlue.copy(0.3f), EmeraldGlow.copy(0.3f)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FitnessCenter,
                                contentDescription = null,
                                tint = tokens.accentCyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    val exCount = todayRoutine?.parsedExercises()?.size ?: 0
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoPill("$exCount exercises")
                        InfoPill("${todayLog?.completedSets ?: activeSession?.completedSets ?: 0} sets done")
                        if ((todayLog?.durationSec ?: activeSession?.elapsedSec ?: 0L) > 0L) {
                            InfoPill(DateUtils.formatDuration(activeSession?.elapsedSec ?: todayLog?.durationSec ?: 0L))
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    GlassGradientButton(
                        text = when {
                            activeSession != null -> "RESUME WORKOUT"
                            todayRoutine?.restDay == true -> "VIEW RECOVERY / SPLIT"
                            todayLog != null -> "CONTINUE WORKOUT"
                            else -> "START WORKOUT"
                        },
                        icon = Icons.Filled.PlayArrow,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "start_workout_button",
                        onClick = {
                            if (todayRoutine != null && !todayRoutine.restDay && activeSession == null) {
                                viewModel.startWorkout(todayRoutine, todayKey)
                            }
                            onNavigateToWorkout()
                        }
                    )
                }
            }
        }

        // Daily Summary & Energy Balance
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToNutrition,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Calories & Macros", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        Text(
                            text = "${remainingKcal.toInt()} kcal left",
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.accentEmerald
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SmallMetric("Consumed", "${consumedKcal.toInt()} kcal", Icons.Filled.LocalFireDepartment, SkyBlue)
                        SmallMetric("Burned (est.)", "${totalActiveBurnEst.toInt()} kcal", Icons.Filled.LocalFireDepartment, EmeraldGlow)
                        SmallMetric("Target", "${profile.dailyCaloriesTarget.toInt()} kcal", Icons.Outlined.EmojiEvents, CyanGlow)
                    }
                    Spacer(Modifier.height(14.dp))
                    GlassMacroBar("Protein", proteinG.toFloat(), profile.proteinTargetG.toFloat(), "g", listOf(CyanGlow, EmeraldGlow))
                    Spacer(Modifier.height(8.dp))
                    GlassMacroBar("Carbs", carbsG.toFloat(), profile.carbsTargetG.toFloat(), "g", listOf(ElectricBlue, SkyBlue))
                    Spacer(Modifier.height(8.dp))
                    GlassMacroBar("Fat", fatG.toFloat(), profile.fatTargetG.toFloat(), "g", listOf(EmeraldGlow, MintBright))
                }
            }
        }

        // Water + Steps + Sleep Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    accentTint = SkyBlue,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WaterDrop, null, tint = CyanGlow, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Hydration", style = MaterialTheme.typography.labelLarge, color = tokens.textSecondary)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${waterMl} ml",
                            style = MetricMediumStyle,
                            color = tokens.textPrimary
                        )
                        Text(
                            text = "of ${profile.waterTargetMl} ml",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textTertiary
                        )
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SkyBlue.copy(alpha = 0.25f))
                                .testTag("today_add_water_btn")
                                .clickable { viewModel.adjustWater(todayKey, 250L) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("250 ml", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onNavigateToProgress,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.DirectionsWalk, null, tint = EmeraldGlow, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Steps", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                                Text("$steps / ${profile.stepTarget}", style = MetricMediumStyle.copy(fontSize = 15.sp), color = tokens.textPrimary)
                            }
                        }
                    }
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onNavigateToProgress,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Bedtime, null, tint = CyanGlow, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Sleep", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                                Text(
                                    text = if (sleepHours > 0) String.format("%.1f hrs", sleepHours) else "Log sleep",
                                    style = MetricMediumStyle.copy(fontSize = 15.sp),
                                    color = tokens.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Training Summary Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column {
                    Text("Today's Training Summary", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBlock("Exercises", "${todayLog?.completedExercises ?: 0}/${todayRoutine?.parsedExercises()?.size ?: 0}")
                        StatBlock("Sets", "${todayLog?.completedSets ?: activeSession?.completedSets ?: 0}")
                        StatBlock("Volume", DateUtils.formatWeight(todayLog?.totalVolumeKg ?: 0.0, profile.weightUnit))
                        StatBlock("Burn est.", "${workoutBurnEst.toInt()} kcal")
                    }
                }
            }
        }

        // Today's Exercise Checklist Preview
        if (todayRoutine != null && todayRoutine.parsedExercises().isNotEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (activeSession == null) viewModel.startWorkout(todayRoutine, todayKey)
                        onNavigateToWorkout()
                    },
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Today's Checklist", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                            Text("Tap to log", style = MaterialTheme.typography.labelMedium, color = tokens.accentCyan)
                        }
                        Spacer(Modifier.height(10.dp))
                        val loggedMap = (activeSession?.takeIf { it.dateKey == todayKey }?.exercises
                            ?: todayLog?.parsedExercises().orEmpty()).associateBy { it.name }
                        todayRoutine.parsedExercises().take(6).forEach { rex ->
                            val exLog = loggedMap[rex.name]
                            val doneCount = exLog?.sets?.count { it.completed } ?: 0
                            val targetCount = exLog?.sets?.size ?: rex.targetSets.toInt()
                            val allDone = doneCount >= targetCount && targetCount > 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (allDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (allDone) StatusCompleted else if (doneCount > 0) StatusPartial else tokens.textTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = rex.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = tokens.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$doneCount/$targetCount sets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (allDone) StatusCompleted else tokens.textSecondary
                                )
                            }
                        }
                        val remaining = todayRoutine.parsedExercises().size - 6
                        if (remaining > 0) {
                            Text(
                                text = "+ $remaining more exercises in Workout tab",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textTertiary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Weekly Activity Volume Graph
        item {
            val last7 = DateUtils.lastNDays(7, todayKey)
            val bars = last7.map { (k, label) ->
                label to (logsByDate[k]?.totalVolumeKg?.toFloat() ?: 0f)
            }
            val maxVol = (bars.maxOfOrNull { it.second } ?: 0f).coerceAtLeast(1000f)
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToProgress,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Weekly Volume", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        Text(
                            text = DateUtils.formatWeight(bars.sumOf { it.second.toDouble() }, profile.weightUnit),
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.accentCyan
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        val barWidth = (size.width / bars.size) * 0.48f
                        val spacing = size.width / bars.size
                        bars.forEachIndexed { idx, (_, vol) ->
                            val x = idx * spacing + (spacing - barWidth) / 2f
                            // Background track
                            drawRoundRect(
                                color = if (tokens.isDark) Color.White.copy(0.07f) else Color.Black.copy(0.06f),
                                topLeft = Offset(x, 0f),
                                size = Size(barWidth, size.height),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            val h = if (vol > 0f) (vol / maxVol).coerceIn(0.08f, 1f) * size.height else 0f
                            if (h > 0f) {
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(CyanGlow, ElectricBlue, EmeraldGlow)),
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(barWidth, h),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        bars.forEach { (label, _) ->
                            Text(label, style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                        }
                    }
                }
            }
        }

        // Recent PRs
        if (prs.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.EmojiEvents, null, tint = EmeraldGlow, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Recent Personal Records", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        }
                        Spacer(Modifier.height(10.dp))
                        prs.take(3).forEach { pr ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(pr.exerciseName, style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
                                Text(
                                    text = "${DateUtils.formatWeight(pr.bestWeightKg, profile.weightUnit)} × ${pr.bestReps}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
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
private fun InfoPill(text: String) {
    val tokens = LocalGlassTokens.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = if (tokens.isDark) 0.1f else 0.6f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = tokens.textPrimary)
    }
}

@Composable
private fun SmallMetric(label: String, value: String, icon: ImageVector, tint: Color) {
    val tokens = LocalGlassTokens.current
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        }
        Text(value, style = MetricMediumStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold), color = tokens.textPrimary)
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    val tokens = LocalGlassTokens.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MetricMediumStyle.copy(fontSize = 15.sp), color = tokens.textPrimary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
    }
}
