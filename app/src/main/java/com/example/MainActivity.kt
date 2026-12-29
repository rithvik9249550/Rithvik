package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.FitnessRepository
import com.example.data.prefs.LocalAppearancePrefs
import com.example.data.prefs.LocalPrefs
import com.example.ui.FitnessViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.glass.FloatingGlassNavBar
import com.example.ui.glass.FloatingRestTimerOverlay
import com.example.ui.glass.GlassCard
import com.example.ui.glass.GlassNavItem
import com.example.ui.glass.ObsidianAmbientBackground
import com.example.ui.glass.rememberGlassLightState
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.BetterEverydayTheme
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LocalGlassTokens
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BetterEverydayAppRoot()
        }
    }
}

@Composable
private fun BetterEverydayAppRoot() {
    val context = LocalContext.current
    val localPrefs = remember(context) { LocalPrefs(context.applicationContext) }
    val appearance by localPrefs.prefs.collectAsStateWithLifecycle(initialValue = LocalAppearancePrefs())

    val glassLight by rememberGlassLightState(
        enabled = appearance.dynamicReflections,
        reducedMotion = appearance.reducedMotion
    )

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    BetterEverydayTheme(
        darkTheme = appearance.darkTheme,
        glassLight = glassLight
    ) {
        val user = currentUser
        if (user == null) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        } else {
            key(user.uid) {
                MainAuthenticatedShell(
                    currentUserId = user.uid,
                    displayName = user.displayName,
                    email = user.email,
                    localPrefs = localPrefs,
                    onSignedOut = { currentUser = null }
                )
            }
        }
    }
}

@Composable
private fun MainAuthenticatedShell(
    currentUserId: String,
    displayName: String?,
    email: String?,
    localPrefs: LocalPrefs,
    onSignedOut: () -> Unit
) {
    val viewModel: FitnessViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val db = FitnessRepository.createConfiguredFirestore(app)
                FitnessViewModel(
                    app = app,
                    repository = FitnessRepository(db),
                    localPrefs = localPrefs,
                    currentUserId = currentUserId,
                    displayName = displayName,
                    email = email
                )
            }
        }
    )

    val navItems = remember {
        listOf(
            GlassNavItem("today", "Today", Icons.Outlined.Home, Icons.Filled.Home),
            GlassNavItem("workout", "Workout", Icons.Outlined.FitnessCenter, Icons.Filled.FitnessCenter),
            GlassNavItem("progress", "Progress", Icons.Outlined.BarChart, Icons.Filled.BarChart),
            GlassNavItem("nutrition", "Nutrition", Icons.Outlined.Restaurant, Icons.Filled.Restaurant),
            GlassNavItem("profile", "Profile", Icons.Outlined.Person, Icons.Filled.Person)
        )
    }

    var activeTab by remember { mutableStateOf("today") }
    val restTimerState by viewModel.restTimerState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2800L)
            viewModel.clearToast()
        }
    }

    // Back handler returns secondary tabs to Today
    BackHandler(enabled = activeTab != "today") {
        activeTab = "today"
    }

    ObsidianAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Crossfade(targetState = activeTab, label = "tab_crossfade") { tab ->
                    when (tab) {
                        "today" -> TodayScreen(
                            viewModel = viewModel,
                            onNavigateToWorkout = { activeTab = "workout" },
                            onNavigateToNutrition = { activeTab = "nutrition" },
                            onNavigateToProgress = { activeTab = "progress" }
                        )
                        "workout" -> WorkoutScreen(viewModel = viewModel)
                        "progress" -> ProgressScreen(
                            viewModel = viewModel,
                            onEditWorkoutHistory = { activeTab = "workout" }
                        )
                        "nutrition" -> NutritionScreen(viewModel = viewModel)
                        "profile" -> ProfileScreen(
                            viewModel = viewModel,
                            onSignedOut = onSignedOut
                        )
                    }
                }
            }

            // Floating Glass Rest Timer Overlay
            FloatingRestTimerOverlay(
                state = restTimerState,
                onStartPreset = { viewModel.restTimer.start(it) },
                onTogglePause = { viewModel.restTimer.togglePause() },
                onReset = { viewModel.restTimer.reset() },
                onAdjust = { viewModel.restTimer.adjust(it) },
                onDismiss = { viewModel.restTimer.dismiss() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 86.dp)
            )

            // Transient Liquid Glass Toast Banner
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 10.dp, start = 20.dp, end = 20.dp)
            ) {
                val tokens = LocalGlassTokens.current
                GlassCard(
                    cornerRadius = 18.dp,
                    accentTint = EmeraldGlow,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = toastMessage ?: "",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.textPrimary
                    )
                }
            }

            // Floating Translucent Glass Bottom Navigation Bar
            FloatingGlassNavBar(
                items = navItems,
                selectedId = activeTab,
                onSelect = { activeTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
