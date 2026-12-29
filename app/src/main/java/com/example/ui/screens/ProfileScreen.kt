package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.firebase.UiState
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.WeightUnit
import com.example.ui.FitnessViewModel
import com.example.ui.auth.signOutUser
import com.example.ui.glass.GlassCard
import com.example.ui.glass.GlassGradientButton
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LocalGlassLight
import com.example.ui.theme.LocalGlassTokens

@Composable
fun ProfileScreen(
    viewModel: FitnessViewModel,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val tokens = LocalGlassTokens.current
    val glassLight = LocalGlassLight.current
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data ?: viewModel.currentProfile

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var age by remember(profile.age) { mutableStateOf(profile.age.toString()) }
    var height by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toInt().toString()) }
    var currentWeight by remember(profile.currentWeightKg) { mutableStateOf(profile.currentWeightKg.toString()) }
    var targetWeight by remember(profile.targetWeightKg) { mutableStateOf(profile.targetWeightKg.toString()) }
    var calTarget by remember(profile.dailyCaloriesTarget) { mutableStateOf(profile.dailyCaloriesTarget.toInt().toString()) }
    var protTarget by remember(profile.proteinTargetG) { mutableStateOf(profile.proteinTargetG.toInt().toString()) }
    var carbsTarget by remember(profile.carbsTargetG) { mutableStateOf(profile.carbsTargetG.toInt().toString()) }
    var fatTarget by remember(profile.fatTargetG) { mutableStateOf(profile.fatTargetG.toInt().toString()) }
    var waterTarget by remember(profile.waterTargetMl) { mutableStateOf(profile.waterTargetMl.toString()) }
    var stepTarget by remember(profile.stepTarget) { mutableStateOf(profile.stepTarget.toString()) }
    var freq by remember(profile.workoutFreqPerWeek) { mutableStateOf(profile.workoutFreqPerWeek.toString()) }
    var restSec by remember(profile.defaultRestSec) { mutableStateOf(profile.defaultRestSec.toString()) }

    var goalMenu by remember { mutableStateOf(false) }
    var actMenu by remember { mutableStateOf(false) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            viewModel.showToast("Enable notification permission in Android settings for reminders.")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("ACCOUNT & PREFERENCES", style = MaterialTheme.typography.labelSmall, color = tokens.accentCyan)
            Text("Profile", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
        }

        // Identity & Cloud Sync Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.better_everyday_emblem),
                        contentDescription = "Profile emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.2.dp, Brush.linearGradient(listOf(CyanGlow, EmeraldGlow)), RoundedCornerShape(18.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.name, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        Text(profile.email.ifBlank { "Google account synced" }, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CloudDone, null, tint = EmeraldGlow, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Offline-first cloud sync active", style = MaterialTheme.typography.labelSmall, color = EmeraldGlow)
                        }
                    }
                }
            }
        }

        // Appearance & Gyroscope Sensor Controls
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentTint = ElectricBlue, contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Palette, null, tint = CyanGlow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Liquid Glass & Sensors", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    }
                    ToggleRow("Obsidian Dark Theme", "Uncheck for frosted porcelain light mode", profile.darkTheme) {
                        viewModel.updateProfile(profile.copy(darkTheme = it))
                    }
                    ToggleRow(
                        "Gyroscope Dynamic Reflections",
                        if (glassLight.isLiveSensor) "Live orientation sensor active" else "Shifts highlights when phone tilts (uses battery)",
                        profile.dynamicReflections
                    ) {
                        viewModel.updateProfile(profile.copy(dynamicReflections = it))
                    }
                    ToggleRow("Reduced Motion", "Keep specular highlights static for accessibility", profile.reducedMotion) {
                        viewModel.updateProfile(profile.copy(reducedMotion = it))
                    }
                }
            }
        }

        // Rest Timer Settings
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Timer, null, tint = CyanGlow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Workout & Rest Timer", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Preferred Weight Unit", style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WeightUnit.entries.forEach { u ->
                                val active = profile.weightUnit == u.name
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) ElectricBlue.copy(0.45f) else Color.White.copy(0.08f))
                                        .clickable { viewModel.updateProfile(profile.copy(weightUnit = u.name)) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(u.name, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else tokens.textSecondary)
                                }
                            }
                        }
                    }
                    ToggleRow("Auto-start Rest Timer", "Starts countdown after completing a set", profile.restAutoStart) {
                        viewModel.updateProfile(profile.copy(restAutoStart = it))
                    }
                    ToggleRow("Rest Timer Sound", "Play subtle beep when rest finishes", profile.restSound) {
                        viewModel.updateProfile(profile.copy(restSound = it))
                    }
                    ToggleRow("Rest Timer Vibration", "Pulse device when rest finishes", profile.restVibration) {
                        viewModel.updateProfile(profile.copy(restVibration = it))
                    }
                }
            }
        }

        // Personal Details & Daily Targets
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Personal Details & Daily Targets", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Age", age, { age = it }, Modifier.weight(1f))
                        NumField("Height cm", height, { height = it }, Modifier.weight(1f))
                        NumField("Freq / wk", freq, { freq = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Weight kg", currentWeight, { currentWeight = it }, Modifier.weight(1f))
                        NumField("Target kg", targetWeight, { targetWeight = it }, Modifier.weight(1f))
                        NumField("Rest sec", restSec, { restSec = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Calories", calTarget, { calTarget = it }, Modifier.weight(1f))
                        NumField("Protein g", protTarget, { protTarget = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Carbs g", carbsTarget, { carbsTarget = it }, Modifier.weight(1f))
                        NumField("Fat g", fatTarget, { fatTarget = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Water ml", waterTarget, { waterTarget = it }, Modifier.weight(1f))
                        NumField("Steps", stepTarget, { stepTarget = it }, Modifier.weight(1f))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Box {
                            TextButton(onClick = { goalMenu = true }) { Text("Goal: ${profile.fitnessGoal} ▾", color = CyanGlow) }
                            DropdownMenu(expanded = goalMenu, onDismissRequest = { goalMenu = false }) {
                                FitnessGoal.entries.forEach { g ->
                                    DropdownMenuItem(text = { Text(g.name) }, onClick = {
                                        viewModel.updateProfile(profile.copy(fitnessGoal = g.name))
                                        goalMenu = false
                                    })
                                }
                            }
                        }
                        Box {
                            TextButton(onClick = { actMenu = true }) { Text("Activity: ${profile.activityLevel} ▾", color = EmeraldGlow) }
                            DropdownMenu(expanded = actMenu, onDismissRequest = { actMenu = false }) {
                                ActivityLevel.entries.forEach { a ->
                                    DropdownMenuItem(text = { Text(a.name) }, onClick = {
                                        viewModel.updateProfile(profile.copy(activityLevel = a.name))
                                        actMenu = false
                                    })
                                }
                            }
                        }
                    }

                    GlassGradientButton(
                        text = "Save Profile & Targets",
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "save_profile_button",
                        onClick = {
                            viewModel.updateProfile(
                                profile.copy(
                                    name = name.trim().ifBlank { "Athlete" },
                                    age = age.toLongOrNull() ?: profile.age,
                                    heightCm = height.toDoubleOrNull() ?: profile.heightCm,
                                    currentWeightKg = currentWeight.toDoubleOrNull() ?: profile.currentWeightKg,
                                    targetWeightKg = targetWeight.toDoubleOrNull() ?: profile.targetWeightKg,
                                    dailyCaloriesTarget = calTarget.toDoubleOrNull() ?: profile.dailyCaloriesTarget,
                                    proteinTargetG = protTarget.toDoubleOrNull() ?: profile.proteinTargetG,
                                    carbsTargetG = carbsTarget.toDoubleOrNull() ?: profile.carbsTargetG,
                                    fatTargetG = fatTarget.toDoubleOrNull() ?: profile.fatTargetG,
                                    waterTargetMl = waterTarget.toLongOrNull() ?: profile.waterTargetMl,
                                    stepTarget = stepTarget.toLongOrNull() ?: profile.stepTarget,
                                    workoutFreqPerWeek = (freq.toLongOrNull() ?: profile.workoutFreqPerWeek).coerceIn(1L, 7L),
                                    defaultRestSec = (restSec.toLongOrNull() ?: profile.defaultRestSec).coerceIn(10L, 600L)
                                )
                            )
                        }
                    )
                }
            }
        }

        // Reminders
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Notifications, null, tint = EmeraldGlow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Smart Reminders", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                    }
                    val requestNotifIfNeeded = { enabled: Boolean ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    ToggleRow("Workout Reminders", "Stay on schedule with your 6-day split", profile.reminderWorkout) {
                        requestNotifIfNeeded(it)
                        viewModel.updateProfile(profile.copy(reminderWorkout = it))
                    }
                    ToggleRow("Water Reminders", "Hydration nudges throughout the day", profile.reminderWater) {
                        requestNotifIfNeeded(it)
                        viewModel.updateProfile(profile.copy(reminderWater = it))
                    }
                    ToggleRow("Meal Reminders", "Keep protein intake consistent", profile.reminderMeal) {
                        requestNotifIfNeeded(it)
                        viewModel.updateProfile(profile.copy(reminderMeal = it))
                    }
                    ToggleRow("Rest-Day Reminders", "Recovery focus on Day 7", profile.reminderRest) {
                        requestNotifIfNeeded(it)
                        viewModel.updateProfile(profile.copy(reminderRest = it))
                    }
                }
            }
        }

        // Export History & Sign Out
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val csv = viewModel.buildExportCsv()
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "Better Everyday Workout History")
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Export Workout History"))
                    },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Download, null, tint = CyanGlow, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    }
                }
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sign_out_button"),
                    accentTint = MaterialTheme.colorScheme.error,
                    onClick = {
                        signOutUser(credentialManager, scope, onSignOutComplete = onSignedOut)
                    },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val tokens = LocalGlassTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun NumField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}
