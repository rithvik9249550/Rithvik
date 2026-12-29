package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.UiState
import com.example.data.model.ActivityLevel
import com.example.data.model.CardioType
import com.example.data.model.CustomFood
import com.example.data.model.FoodEntry
import com.example.data.model.FoodSourceType
import com.example.data.model.IntensityLevel
import com.example.data.model.MealType
import com.example.data.model.NutritionDatabase
import com.example.data.model.RefFood
import com.example.ui.FitnessViewModel
import com.example.ui.glass.GlassCard
import com.example.ui.glass.GlassGradientButton
import com.example.ui.glass.GlassMacroBar
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.MetricLargeStyle
import com.example.ui.theme.MintBright
import com.example.ui.theme.SkyBlue
import com.example.util.DateUtils

@Composable
fun NutritionScreen(viewModel: FitnessViewModel) {
    val tokens = LocalGlassTokens.current
    val todayKey = DateUtils.todayKey()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val foodLogsState by viewModel.foodLogsState.collectAsStateWithLifecycle()
    val customFoodsState by viewModel.customFoodsState.collectAsStateWithLifecycle()
    val activityLogsState by viewModel.activityLogsState.collectAsStateWithLifecycle()
    val workoutLogsState by viewModel.workoutLogsState.collectAsStateWithLifecycle()
    val dailyStatsState by viewModel.dailyStatsState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data ?: viewModel.currentProfile
    val allFoods = (foodLogsState as? UiState.Success)?.data.orEmpty()
    val todayFoods = allFoods.filter { it.dateKey == todayKey }
    val customFoods = (customFoodsState as? UiState.Success)?.data.orEmpty()
    val todayActivities = (activityLogsState as? UiState.Success)?.data.orEmpty().filter { it.dateKey == todayKey }
    val todayWorkoutLog = (workoutLogsState as? UiState.Success)?.data.orEmpty().firstOrNull { it.dateKey == todayKey }
    val todayStat = (dailyStatsState as? UiState.Success)?.data.orEmpty().firstOrNull { it.dateKey == todayKey }

    val consumed = todayFoods.sumOf { it.calories }
    val protein = todayFoods.sumOf { it.proteinG }
    val carbs = todayFoods.sumOf { it.carbsG }
    val fat = todayFoods.sumOf { it.fatG }
    val fibre = todayFoods.sumOf { it.fibreG }
    val remaining = (profile.dailyCaloriesTarget - consumed).coerceAtLeast(0.0)
    val waterMl = todayStat?.waterMl ?: 0L

    val actLevel = enumValues<ActivityLevel>().firstOrNull { it.name == profile.activityLevel } ?: ActivityLevel.MODERATE
    val tdeeEst = NutritionDatabase.estimateTdee(profile.currentWeightKg, profile.heightCm, profile.age, actLevel)
    val workoutBurnEst = todayWorkoutLog?.activeCaloriesEst ?: 0.0
    val cardioBurnEst = todayActivities.sumOf { it.caloriesEst }
    val activeBurnEst = workoutBurnEst + cardioBurnEst

    var addMealTarget by remember { mutableStateOf<MealType?>(null) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }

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
                    Text("FUEL & EXPENDITURE", style = MaterialTheme.typography.labelSmall, color = tokens.accentCyan)
                    Text("Nutrition", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                }
                TextButton(onClick = { showCustomFoodDialog = true }) {
                    Text("+ Custom Food", color = CyanGlow)
                }
            }
        }

        // Daily Calorie & Macro Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Consumed / Target", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            Text(
                                "${consumed.toInt()} / ${profile.dailyCaloriesTarget.toInt()} kcal",
                                style = MetricLargeStyle.copy(fontSize = 22.sp),
                                color = tokens.textPrimary
                            )
                        }
                        Text(
                            "${remaining.toInt()} kcal left",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldGlow
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    GlassMacroBar("Protein", protein.toFloat(), profile.proteinTargetG.toFloat(), "g", listOf(CyanGlow, EmeraldGlow))
                    Spacer(Modifier.height(8.dp))
                    GlassMacroBar("Carbs", carbs.toFloat(), profile.carbsTargetG.toFloat(), "g", listOf(ElectricBlue, SkyBlue))
                    Spacer(Modifier.height(8.dp))
                    GlassMacroBar("Fat", fat.toFloat(), profile.fatTargetG.toFloat(), "g", listOf(EmeraldGlow, MintBright))
                    Spacer(Modifier.height(8.dp))
                    GlassMacroBar("Fibre", fibre.toFloat(), 32f, "g", listOf(SkyBlue, CyanGlow))
                }
            }
        }

        // Hydration Tracker
        item {
            val waterRatio = if (profile.waterTargetMl > 0) (waterMl.toFloat() / profile.waterTargetMl.toFloat()).coerceIn(0f, 1f) else 0f
            GlassCard(modifier = Modifier.fillMaxWidth(), accentTint = SkyBlue, contentPadding = PaddingValues(16.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WaterDrop, null, tint = CyanGlow, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Water Intake", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        }
                        Text("$waterMl / ${profile.waterTargetMl} ml", style = MaterialTheme.typography.labelLarge, color = CyanGlow)
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(Color.White.copy(0.08f))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(waterRatio).height(10.dp).clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(ElectricBlue, CyanGlow, EmeraldGlow)))
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WaterChip("-250 ml", Modifier.weight(1f)) { viewModel.adjustWater(todayKey, -250L) }
                        WaterChip("+250 ml", Modifier.weight(1f)) { viewModel.adjustWater(todayKey, 250L) }
                        WaterChip("+500 ml", Modifier.weight(1f)) { viewModel.adjustWater(todayKey, 500L) }
                    }
                }
            }
        }

        // Meals Diary
        items(MealType.entries) { mealType ->
            val items = todayFoods.filter { it.mealType == mealType.name }
            val mealKcal = items.sumOf { it.calories }
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(mealType.label, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                            Text("${mealKcal.toInt()} kcal", style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                        }
                        IconButton(
                            onClick = { addMealTarget = mealType },
                            modifier = Modifier
                                .testTag("add_food_${mealType.name.lowercase()}")
                                .clip(CircleShape)
                                .background(SkyBlue.copy(0.24f))
                        ) {
                            Icon(Icons.Filled.Add, "Add food to ${mealType.label}", tint = Color.White)
                        }
                    }

                    if (items.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        items.forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.foodName, style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
                                    Text(
                                        text = "${(entry.servingGrams * entry.quantity).toInt()}g • P ${entry.proteinG.toInt()}g  C ${entry.carbsG.toInt()}g  F ${entry.fatG.toInt()}g • ${if (entry.sourceType == FoodSourceType.ESTIMATE.name) "Est." else entry.sourceType}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textTertiary
                                    )
                                }
                                Text("${entry.calories.toInt()}", style = MaterialTheme.typography.labelLarge, color = CyanGlow)
                                IconButton(onClick = { viewModel.updateFood(entry.copy(favorite = !entry.favorite)) }) {
                                    Icon(
                                        imageVector = if (entry.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Toggle favorite",
                                        tint = if (entry.favorite) EmeraldGlow else tokens.textTertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteFood(entry.id) }) {
                                    Icon(Icons.Filled.Delete, "Delete food", tint = tokens.textTertiary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Calorie Burn Tracker
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentTint = EmeraldGlow, contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalFireDepartment, null, tint = EmeraldGlow, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Calorie Burn (Estimated)", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        }
                        IconButton(onClick = { showActivityDialog = true }) {
                            Icon(Icons.Filled.Add, "Log activity", tint = EmeraldGlow)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Workout (est.): ${workoutBurnEst.toInt()} kcal", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        Text("Cardio (est.): ${cardioBurnEst.toInt()} kcal", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                    }
                    Text(
                        "Active Burn: ~${activeBurnEst.toInt()} kcal  |  Est. TDEE: ~${tdeeEst.toInt()} kcal",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldGlow
                    )
                    Text(
                        "Values are MET-based estimates. Manual workouts are kept separate from logged cardio to avoid double-counting. Health Connect auto-sync is ready for supported device builds.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textTertiary
                    )
                    todayActivities.forEach { act ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.DirectionsRun, null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${act.title} • ${act.durationMin.toInt()} min (${act.intensity})", style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                                Text("~${act.caloriesEst.toInt()} kcal est.", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                            }
                            IconButton(onClick = { viewModel.deleteActivity(act.id) }) {
                                Icon(Icons.Filled.Delete, "Delete activity", tint = tokens.textTertiary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    addMealTarget?.let { mealType ->
        FoodSearchDialog(
            mealType = mealType,
            customFoods = customFoods,
            favorites = allFoods.filter { it.favorite }.distinctBy { it.foodName },
            onDismiss = { addMealTarget = null },
            onAddFood = { entry ->
                viewModel.addFood(entry.copy(dateKey = todayKey, mealType = mealType.name))
                addMealTarget = null
            }
        )
    }

    if (showCustomFoodDialog) {
        CustomFoodDialog(
            onDismiss = { showCustomFoodDialog = false },
            onSave = {
                viewModel.addCustomFood(it)
                showCustomFoodDialog = false
            }
        )
    }

    if (showActivityDialog) {
        LogActivityDialog(
            onDismiss = { showActivityDialog = false },
            onLog = { type, title, mins, intensity ->
                viewModel.addActivity(todayKey, type, title, mins, intensity)
                showActivityDialog = false
            }
        )
    }
}

@Composable
private fun WaterChip(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val tokens = LocalGlassTokens.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(SkyBlue.copy(alpha = 0.2f))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary)
    }
}

@Composable
private fun FoodSearchDialog(
    mealType: MealType,
    customFoods: List<CustomFood>,
    favorites: List<FoodEntry>,
    onDismiss: () -> Unit,
    onAddFood: (FoodEntry) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedRef by remember { mutableStateOf<RefFood?>(null) }
    var grams by remember { mutableStateOf("100") }
    var qty by remember { mutableStateOf("1") }

    val combined = remember(customFoods) {
        customFoods.map {
            RefFood(it.name, it.category, it.caloriesPer100g, it.proteinPer100g, it.carbsPer100g, it.fatPer100g, it.fibrePer100g, it.defaultServingG, FoodSourceType.CUSTOM)
        } + NutritionDatabase.foods
    }
    val matches = remember(query, combined) {
        if (query.isBlank()) combined.take(25)
        else combined.filter { it.name.lowercase().contains(query.trim().lowercase()) || it.category.lowercase().contains(query.trim().lowercase()) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to ${mealType.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selectedRef == null) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search chicken, eggs, rice, oats...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (favorites.isNotEmpty() && query.isBlank()) {
                        Text("Favorites / Recent", style = MaterialTheme.typography.labelSmall)
                        favorites.take(3).forEach { fav ->
                            Text(
                                text = "★ ${fav.foodName} (${fav.calories.toInt()} kcal)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldGlow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAddFood(fav.copy(id = "")) }
                                    .padding(vertical = 6.dp)
                            )
                        }
                    }
                    LazyColumn(modifier = Modifier.height(220.dp)) {
                        items(matches) { food ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedRef = food
                                        grams = food.defaultServingG.toInt().toString()
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "${food.kcalPer100g.toInt()} kcal • P ${food.proteinPer100g.toInt()}g / 100g • ${food.source.label}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Icon(Icons.Filled.Add, null, tint = SkyBlue)
                            }
                        }
                    }
                } else {
                    val f = selectedRef!!
                    Text(f.name, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = grams,
                            onValueChange = { grams = it },
                            label = { Text("Grams") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = qty,
                            onValueChange = { qty = it },
                            label = { Text("Qty") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    val factor = ((grams.toDoubleOrNull() ?: f.defaultServingG) / 100.0) * (qty.toDoubleOrNull() ?: 1.0)
                    Text(
                        "Total: ${(f.kcalPer100g * factor).toInt()} kcal • P ${(f.proteinPer100g * factor).toInt()}g • C ${(f.carbsPer100g * factor).toInt()}g • F ${(f.fatPer100g * factor).toInt()}g",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = { selectedRef = null }) { Text("← Change food") }
                }
            }
        },
        confirmButton = {
            if (selectedRef != null) {
                TextButton(onClick = {
                    val f = selectedRef!!
                    val g = (grams.toDoubleOrNull() ?: f.defaultServingG).coerceAtLeast(1.0)
                    val q = (qty.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
                    val factor = (g / 100.0) * q
                    onAddFood(
                        FoodEntry(
                            foodName = f.name,
                            servingGrams = g,
                            quantity = q,
                            calories = f.kcalPer100g * factor,
                            proteinG = f.proteinPer100g * factor,
                            carbsG = f.carbsPer100g * factor,
                            fatG = f.fatPer100g * factor,
                            fibreG = f.fibrePer100g * factor,
                            sourceType = f.source.name
                        )
                    )
                }) { Text("Add") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun CustomFoodDialog(onDismiss: () -> Unit, onSave: (CustomFood) -> Unit) {
    var name by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var fibre by remember { mutableStateOf("0") }
    var serving by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Food (per 100g)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = kcal, onValueChange = { kcal = it }, label = { Text("kcal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = serving, onValueChange = { serving = it }, label = { Text("Serving g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("Prot g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it }, label = { Text("Carb g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Fat g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = fibre, onValueChange = { fibre = it }, label = { Text("Fibre g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        CustomFood(
                            name = name.trim(),
                            category = "Custom",
                            caloriesPer100g = kcal.toDoubleOrNull() ?: 0.0,
                            proteinPer100g = protein.toDoubleOrNull() ?: 0.0,
                            carbsPer100g = carbs.toDoubleOrNull() ?: 0.0,
                            fatPer100g = fat.toDoubleOrNull() ?: 0.0,
                            fibrePer100g = fibre.toDoubleOrNull() ?: 0.0,
                            defaultServingG = serving.toDoubleOrNull() ?: 100.0
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun LogActivityDialog(
    onDismiss: () -> Unit,
    onLog: (CardioType, String, Double, IntensityLevel) -> Unit
) {
    var type by remember { mutableStateOf(CardioType.WALKING) }
    var intensity by remember { mutableStateOf(IntensityLevel.MODERATE) }
    var title by remember { mutableStateOf("") }
    var mins by remember { mutableStateOf("30") }
    var typeMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Activity") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    TextButton(onClick = { typeMenu = true }) { Text("Type: ${type.label} ▾") }
                    DropdownMenu(expanded = typeMenu, onDismissRequest = { typeMenu = false }) {
                        CardioType.entries.forEach { t ->
                            DropdownMenuItem(text = { Text(t.label) }, onClick = { type = t; typeMenu = false })
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (optional)") }, singleLine = true)
                OutlinedTextField(
                    value = mins,
                    onValueChange = { mins = it },
                    label = { Text("Duration (minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IntensityLevel.entries.forEach { lvl ->
                        val active = lvl == intensity
                        TextButton(onClick = { intensity = lvl }) {
                            Text(lvl.label, color = if (active) EmeraldGlow else Color.Gray)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onLog(type, title.trim(), (mins.toDoubleOrNull() ?: 30.0).coerceAtLeast(1.0), intensity)
            }) { Text("Log") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
