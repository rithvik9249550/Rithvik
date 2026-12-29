package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.UiState
import com.example.data.model.LoggedExercise
import com.example.data.model.RoutineExercise
import com.example.data.model.SetEntry
import com.example.data.model.TrackingType
import com.example.data.model.WorkoutRoutine
import com.example.data.model.WorkoutStatus
import com.example.data.model.normalizeExerciseKey
import com.example.ui.ActiveWorkoutSession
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
import com.example.ui.theme.StatusRest
import com.example.util.DateUtils

@Composable
fun WorkoutScreen(viewModel: FitnessViewModel) {
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val routinesState by viewModel.routinesState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data ?: viewModel.currentProfile
    val routines = (routinesState as? UiState.Success)?.data.orEmpty()

    if (activeSession != null) {
        ActiveWorkoutView(
            session = activeSession!!,
            weightUnit = profile.weightUnit,
            userBodyweightKg = profile.currentWeightKg,
            viewModel = viewModel
        )
    } else {
        RoutinesListView(
            routines = routines,
            viewModel = viewModel
        )
    }
}

@Composable
private fun RoutinesListView(
    routines: List<WorkoutRoutine>,
    viewModel: FitnessViewModel
) {
    val tokens = LocalGlassTokens.current
    var searchQuery by remember { mutableStateOf("") }
    var showCreateRoutineDialog by remember { mutableStateOf(false) }

    val filtered = remember(routines, searchQuery) {
        if (searchQuery.isBlank()) routines
        else {
            val q = searchQuery.trim().lowercase()
            routines.filter { r ->
                r.name.lowercase().contains(q) ||
                    r.focus.lowercase().contains(q) ||
                    r.parsedExercises().any { it.name.lowercase().contains(q) }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TRAINING SPLIT", style = MaterialTheme.typography.labelSmall, color = tokens.accentCyan)
                    Text("Workouts", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { viewModel.restTimer.show() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (tokens.isDark) 0.1f else 0.6f))
                    ) {
                        Icon(Icons.Filled.Timer, "Open rest timer", tint = tokens.accentCyan)
                    }
                    IconButton(
                        onClick = { showCreateRoutineDialog = true },
                        modifier = Modifier
                            .testTag("create_routine_btn")
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricBlue, EmeraldGlow)))
                    ) {
                        Icon(Icons.Filled.Add, "Create custom routine", tint = Color.White)
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, null, tint = tokens.textSecondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = tokens.textPrimary),
                        cursorBrush = SolidColor(CyanGlow),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) {
                                Text("Search routines or exercises...", color = tokens.textTertiary, style = MaterialTheme.typography.bodyLarge)
                            }
                            inner()
                        }
                    )
                }
            }
        }

        itemsIndexed(filtered, key = { _, r -> r.id }) { _, routine ->
            val exercises = routine.parsedExercises()
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentTint = if (routine.restDay) StatusRest else null,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DAY ${routine.dayNumber}${if (routine.restDay) " • RECOVERY" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (routine.restDay) StatusRest else tokens.accentCyan
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(routine.name, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                            Text(routine.focus, style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
                        }
                        Row {
                            IconButton(onClick = { viewModel.duplicateRoutine(routine) }) {
                                Icon(Icons.Filled.ContentCopy, "Duplicate routine", tint = tokens.textSecondary, modifier = Modifier.size(18.dp))
                            }
                            if (routine.id.startsWith("custom_")) {
                                IconButton(onClick = { viewModel.deleteRoutine(routine.id) }) {
                                    Icon(Icons.Filled.Delete, "Delete custom routine", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    if (!routine.restDay) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = exercises.take(5).joinToString(" • ") { it.name } +
                                if (exercises.size > 5) "  +${exercises.size - 5} more" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        GlassGradientButton(
                            text = "Start Day ${routine.dayNumber} (${exercises.size} exercises)",
                            icon = Icons.Filled.PlayArrow,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "start_routine_${routine.id}",
                            onClick = { viewModel.startWorkout(routine, DateUtils.todayKey()) }
                        )
                    } else {
                        Spacer(Modifier.height(12.dp))
                        GlassGradientButton(
                            text = "Mark Today as Rest Day",
                            icon = Icons.Filled.Check,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { viewModel.markDateStatus(DateUtils.todayKey(), WorkoutStatus.REST, routine) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateRoutineDialog) {
        CreateRoutineDialog(
            onDismiss = { showCreateRoutineDialog = false },
            onSave = { name, focus, dayNum, exerciseNames ->
                val exList = exerciseNames.map { n ->
                    RoutineExercise(
                        id = normalizeExerciseKey(n),
                        name = n,
                        muscleGroup = "Custom",
                        targetSets = 3L,
                        targetReps = "8-12",
                        trackingType = TrackingType.WEIGHTED.name
                    )
                }
                val r = WorkoutRoutine(
                    id = "custom_${System.currentTimeMillis() % 100000}",
                    dayNumber = dayNum.toLong().coerceIn(1, 30),
                    name = name,
                    focus = focus,
                    restDay = false,
                    sortOrder = (routines.maxOfOrNull { it.sortOrder } ?: 7L) + 1L
                )
                viewModel.createOrUpdateRoutine(r, exList)
                showCreateRoutineDialog = false
            }
        )
    }
}

@Composable
private fun ActiveWorkoutView(
    session: ActiveWorkoutSession,
    weightUnit: String,
    userBodyweightKg: Double,
    viewModel: FitnessViewModel
) {
    val tokens = LocalGlassTokens.current
    var showAddExerciseDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Session Header
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentTint = ElectricBlue,
                contentPadding = PaddingValues(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (session.isEditingHistory) "EDITING ${session.dateKey}" else "LIVE SESSION • DAY ${session.dayNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.accentCyan
                            )
                            Text(session.routineName, style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
                        }
                        Row {
                            IconButton(onClick = { viewModel.restTimer.show() }) {
                                Icon(Icons.Filled.Timer, "Rest timer", tint = tokens.accentEmerald)
                            }
                            IconButton(onClick = { viewModel.discardActiveSession() }) {
                                Icon(Icons.Filled.Close, "Close session", tint = tokens.textSecondary)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${session.completedSets}/${session.totalSets} sets done",
                            style = MetricMediumStyle.copy(fontSize = 14.sp),
                            color = EmeraldGlow
                        )
                        Text(
                            text = DateUtils.formatDuration(session.elapsedSec),
                            style = MetricMediumStyle.copy(fontSize = 14.sp),
                            color = tokens.textPrimary
                        )
                        Text(
                            text = if (session.lastSavedMs > 0L) "Auto-saved" else "Saving...",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textSecondary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(session.completionFraction.coerceIn(0f, 1f))
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(ElectricBlue, CyanGlow, EmeraldGlow)))
                        )
                    }
                }
            }
        }

        // Exercises with individual set tracking
        itemsIndexed(session.exercises, key = { idx, ex -> "${ex.id}_$idx" }) { exIndex, ex ->
            ExerciseLogCard(
                exercise = ex,
                weightUnit = weightUnit,
                userBodyweightKg = userBodyweightKg,
                suggestion = viewModel.overloadSuggestion(ex),
                onCopyPrevious = { viewModel.copyPreviousSets(exIndex) },
                onAddSet = { viewModel.addSet(exIndex) },
                onRemoveSet = { viewModel.removeLastSet(exIndex) },
                onNotesChange = { viewModel.updateSessionExerciseNotes(exIndex, it) },
                onUpdateSet = { setIdx, w, added, assist, reps, done ->
                    viewModel.updateSet(exIndex, setIdx, w, added, assist, reps, done)
                }
            )
        }

        // Add Exercise & Finish Buttons
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showAddExerciseDialog = true },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Add, null, tint = tokens.accentCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Add Exercise to Session", style = MaterialTheme.typography.labelLarge, color = tokens.accentCyan)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassGradientButton(
                    text = "FINISH & SAVE",
                    icon = Icons.Filled.Check,
                    modifier = Modifier.weight(1f),
                    testTag = "finish_workout_button",
                    onClick = { viewModel.finishAndSaveSession() }
                )
            }
        }
    }

    if (showAddExerciseDialog) {
        AddExerciseDialog(
            onDismiss = { showAddExerciseDialog = false },
            onAdd = { name, muscle, type ->
                viewModel.addExerciseToActiveSession(name, muscle, type)
                showAddExerciseDialog = false
            }
        )
    }
}

@Composable
private fun ExerciseLogCard(
    exercise: LoggedExercise,
    weightUnit: String,
    userBodyweightKg: Double,
    suggestion: String?,
    onCopyPrevious: () -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: () -> Unit,
    onNotesChange: (String) -> Unit,
    onUpdateSet: (Int, Double?, Double?, Double?, Int?, Boolean?) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val unitStr = DateUtils.unitLabel(weightUnit)
    var showNotes by remember { mutableStateOf(exercise.notes.isNotBlank()) }
    val type = exercise.trackingEnum
    val volumeKg = exercise.sets.sumOf { it.effectiveVolumeKg(userBodyweightKg, type) }
    val hasPr = exercise.sets.any { it.personalRecord }

    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(exercise.name, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        if (hasPr) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Outlined.EmojiEvents, "Personal record", tint = EmeraldGlow, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = "${exercise.muscleGroup} • ${type.name.lowercase().replaceFirstChar { it.uppercase() }} • Vol ${DateUtils.formatWeight(volumeKg, weightUnit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary
                    )
                }
                Row {
                    IconButton(onClick = onCopyPrevious) {
                        Icon(Icons.Filled.ContentCopy, "Copy previous workout sets", tint = tokens.accentCyan, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { showNotes = !showNotes }) {
                        Icon(Icons.Outlined.NoteAlt, "Exercise notes", tint = tokens.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (suggestion != null) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldGlow.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.TrendingUp, null, tint = EmeraldGlow, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(suggestion, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = EmeraldGlow)
                }
            }

            if (showNotes) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = exercise.notes,
                    onValueChange = onNotesChange,
                    placeholder = { Text("Form cues or exercise notes...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(10.dp))
            // Table Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary, modifier = Modifier.width(34.dp))
                Text(
                    text = when (type) {
                        TrackingType.PULLUP -> "ADD($unitStr)"
                        TrackingType.ASSISTED -> "AST($unitStr)"
                        TrackingType.BODYWEIGHT -> "BW"
                        else -> "WT($unitStr)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textTertiary,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                if (type == TrackingType.PULLUP) {
                    Text(
                        "AST($unitStr)",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textTertiary,
                        modifier = Modifier.weight(0.9f),
                        textAlign = TextAlign.Center
                    )
                }
                Text("REPS", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
                Text("DONE", style = MaterialTheme.typography.labelSmall, color = tokens.textTertiary, modifier = Modifier.width(48.dp), textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(6.dp))

            exercise.sets.forEachIndexed { idx, set ->
                SetEditorRow(
                    set = set,
                    trackingType = type,
                    weightUnit = weightUnit,
                    onUpdate = { w, added, assist, reps, done ->
                        onUpdateSet(idx, w, added, assist, reps, done)
                    }
                )
                if (set.prevWeightKg > 0 || set.prevReps > 0) {
                    Text(
                        text = "Prev: ${DateUtils.formatWeight(set.prevWeightKg, weightUnit)} × ${set.prevReps}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = tokens.textTertiary,
                        modifier = Modifier.padding(start = 38.dp, bottom = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SkyBlue.copy(alpha = 0.16f))
                        .clickable { onAddSet() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Add, null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Set", style = MaterialTheme.typography.labelMedium, color = CyanGlow)
                    }
                }
                if (exercise.sets.size > 1) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onRemoveSet() }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Remove, null, tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Remove", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetEditorRow(
    set: SetEntry,
    trackingType: TrackingType,
    weightUnit: String,
    onUpdate: (Double?, Double?, Double?, Int?, Boolean?) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val initialWeight = when (trackingType) {
        TrackingType.PULLUP -> set.addedWeightKg
        TrackingType.ASSISTED -> set.assistanceKg
        else -> set.weightKg
    }
    var weightText by remember(set.setNumber, initialWeight, weightUnit) {
        mutableStateOf(if (initialWeight == 0.0) "" else DateUtils.formatWeightValueOnly(initialWeight, weightUnit))
    }
    var assistText by remember(set.setNumber, set.assistanceKg, weightUnit) {
        mutableStateOf(if (set.assistanceKg == 0.0) "" else DateUtils.formatWeightValueOnly(set.assistanceKg, weightUnit))
    }
    var repsText by remember(set.setNumber, set.reps) {
        mutableStateOf(if (set.reps == 0) "" else set.reps.toString())
    }

    val rowBg = if (set.completed) StatusCompleted.copy(alpha = 0.14f) else Color.White.copy(alpha = if (tokens.isDark) 0.04f else 0.4f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(rowBg)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${set.setNumber}",
            style = MetricMediumStyle.copy(fontSize = 14.sp),
            color = if (set.completed) StatusCompleted else tokens.textSecondary,
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.Center
        )

        if (trackingType == TrackingType.BODYWEIGHT) {
            Text(
                "BW",
                style = MaterialTheme.typography.labelLarge,
                color = tokens.textSecondary,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
        } else {
            CompactNumberCell(
                value = weightText,
                placeholder = "0",
                modifier = Modifier.weight(1f).padding(horizontal = 3.dp),
                onValueChange = { txt ->
                    weightText = txt
                    val kg = DateUtils.parseToKg(txt, weightUnit)
                    when (trackingType) {
                        TrackingType.PULLUP -> onUpdate(null, kg, null, null, null)
                        TrackingType.ASSISTED -> onUpdate(null, null, kg, null, null)
                        else -> onUpdate(kg, null, null, null, null)
                    }
                }
            )
        }

        if (trackingType == TrackingType.PULLUP) {
            CompactNumberCell(
                value = assistText,
                placeholder = "0",
                modifier = Modifier.weight(0.9f).padding(horizontal = 3.dp),
                onValueChange = { txt ->
                    assistText = txt
                    onUpdate(null, null, DateUtils.parseToKg(txt, weightUnit), null, null)
                }
            )
        }

        CompactNumberCell(
            value = repsText,
            placeholder = "0",
            modifier = Modifier.weight(0.9f).padding(horizontal = 3.dp),
            onValueChange = { txt ->
                repsText = txt
                onUpdate(null, null, null, txt.toIntOrNull() ?: 0, null)
            }
        )

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(48.dp)
                .clickable { onUpdate(null, null, null, null, !set.completed) },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (set.completed) Brush.linearGradient(listOf(EmeraldGlow, CyanGlow))
                        else Brush.linearGradient(listOf(Color.White.copy(0.1f), Color.White.copy(0.05f)))
                    )
                    .border(
                        width = 1.dp,
                        color = if (set.completed) Color.Transparent else tokens.borderSubtle,
                        shape = RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (set.completed) {
                    Icon(Icons.Filled.Check, "Completed", tint = Color.White, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun CompactNumberCell(
    value: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit
) {
    val tokens = LocalGlassTokens.current
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (tokens.isDark) Color.Black.copy(0.32f) else Color.White.copy(0.85f))
            .border(1.dp, tokens.borderSubtle, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MetricMediumStyle.copy(
                fontSize = 14.sp,
                color = tokens.textPrimary,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(CyanGlow),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = MetricMediumStyle.copy(fontSize = 14.sp), color = tokens.textTertiary)
                    }
                    inner()
                }
            }
        )
    }
}

@Composable
private fun CreateRoutineDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var focus by remember { mutableStateOf("") }
    var dayNum by remember { mutableStateOf("1") }
    var exercisesText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Routine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Routine Name") }, singleLine = true)
                OutlinedTextField(value = focus, onValueChange = { focus = it }, label = { Text("Focus / Muscle Groups") }, singleLine = true)
                OutlinedTextField(
                    value = dayNum,
                    onValueChange = { dayNum = it },
                    label = { Text("Split Day #") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = exercisesText,
                    onValueChange = { exercisesText = it },
                    label = { Text("Exercises (comma-separated)") },
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        val list = exercisesText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        onSave(name.trim(), focus.trim(), dayNum.toIntOrNull() ?: 1, list.ifEmpty { listOf("Custom Exercise") })
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddExerciseDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, TrackingType) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("Chest") }
    var selectedType by remember { mutableStateOf(TrackingType.WEIGHTED) }
    var menuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Exercise") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Exercise Name") }, singleLine = true)
                OutlinedTextField(value = muscle, onValueChange = { muscle = it }, label = { Text("Muscle Group") }, singleLine = true)
                Box {
                    TextButton(onClick = { menuExpanded = true }) {
                        Text("Type: ${selectedType.name}")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        TrackingType.entries.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.name) },
                                onClick = { selectedType = t; menuExpanded = false }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onAdd(name, muscle, selectedType) }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
