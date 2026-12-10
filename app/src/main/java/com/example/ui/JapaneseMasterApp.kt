package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ads.RewardedAdManager
import com.example.data.ai.SenseiAiRepository
import com.example.data.firebase.signOutUser
import com.example.data.local.AppPreferences
import com.example.data.local.NetworkMonitor
import com.example.data.local.UserPreferencesStore
import com.example.data.notifications.WorldChatNotificationHelper
import com.example.data.repository.LearningRepository
import com.example.data.repository.WorldChatRepository
import com.example.data.speech.JapaneseSpeechEngine
import com.example.ui.components.AcademyTopBar
import com.example.ui.components.CoinUnlockConfirmationDialog
import com.example.ui.components.OfflineStatusStrip
import com.example.ui.screens.AdventureWorldScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityChatRoomScreen
import com.example.ui.screens.CreateCommunityScreen
import com.example.ui.screens.GrammarAcademyScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.JlptPrepScreen
import com.example.ui.screens.KanaAcademyScreen
import com.example.ui.screens.KanjiAcademyScreen
import com.example.ui.screens.LearnHubScreen
import com.example.ui.screens.ListeningPracticeScreen
import com.example.ui.screens.OfflineDownloadManagerScreen
import com.example.ui.screens.ProfileOnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReadingPracticeScreen
import com.example.ui.screens.RevisionCenterScreen
import com.example.ui.screens.RewardCenterScreen
import com.example.ui.screens.SenseiChatScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeakingPracticeScreen
import com.example.ui.screens.VocabularyDictionaryScreen
import com.example.ui.screens.WorldChatMainScreen
import com.example.ui.screens.WritingPracticeScreen
import com.example.ui.theme.JapaneseMasterTheme
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SenseiViewModel
import com.example.ui.viewmodel.WorldChatViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private data class TopNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val topLevelDestinations = listOf(
    TopNavDestination("home", "Home", Icons.Default.Home),
    TopNavDestination("learn", "Learn", Icons.AutoMirrored.Filled.MenuBook),
    TopNavDestination("adventure", "World", Icons.Default.Explore),
    TopNavDestination("sensei", "Sensei", Icons.Default.AutoAwesome),
    TopNavDestination("rewards", "Rewards", Icons.Default.CardGiftcard)
)

private val topLevelRoutes = topLevelDestinations.map { it.route }.toSet()

@Composable
fun JapaneseMasterApp() {
    val context = LocalContext.current
    val preferencesStore = remember(context) { UserPreferencesStore(context.applicationContext) }
    val prefs by preferencesStore.preferences.collectAsStateWithLifecycle(initialValue = AppPreferences())

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    JapaneseMasterTheme(darkTheme = prefs.darkMode) {
        val uid = currentUser?.uid
        if (uid == null) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        } else {
            key(uid) {
                AuthenticatedAppShell(
                    uid = uid,
                    preferencesStore = preferencesStore,
                    onSignedOut = { currentUser = Firebase.auth.currentUser }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    uid: String,
    preferencesStore: UserPreferencesStore,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext

    val sharedRepository = remember(uid) { LearningRepository(appContext) }
    val mainViewModel: MainViewModel = viewModel(
        key = "main_$uid",
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    userId = uid,
                    repository = sharedRepository,
                    preferencesStore = preferencesStore,
                    networkMonitor = NetworkMonitor(appContext),
                    speechEngine = JapaneseSpeechEngine(appContext),
                    rewardedAdManager = RewardedAdManager()
                )
            }
        }
    )

    val senseiViewModel: SenseiViewModel = viewModel(
        key = "sensei_$uid",
        factory = viewModelFactory {
            initializer {
                SenseiViewModel(
                    userId = uid,
                    learningRepository = sharedRepository,
                    aiRepository = SenseiAiRepository()
                )
            }
        }
    )

    val worldChatRepository = remember(uid) { WorldChatRepository(appContext) }
    val worldChatViewModel: WorldChatViewModel = viewModel(
        key = "worldchat_$uid",
        factory = viewModelFactory {
            initializer {
                WorldChatViewModel(
                    userId = uid,
                    repository = worldChatRepository,
                    preferencesStore = preferencesStore,
                    notificationHelper = WorldChatNotificationHelper(appContext)
                )
            }
        }
    )

    val credentialManager = remember(context) { CredentialManager.create(context) }
    val authScope = rememberCoroutineScope()

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val isSavingOnboarding by mainViewModel.isSavingOnboarding.collectAsStateWithLifecycle()
    val onboardingError by mainViewModel.onboardingError.collectAsStateWithLifecycle()
    val isOnline by mainViewModel.isOnline.collectAsStateWithLifecycle()
    val statusBanner by mainViewModel.statusBanner.collectAsStateWithLifecycle()
    val worldChatBanner by worldChatViewModel.chatBanner.collectAsStateWithLifecycle()
    val pendingUnlock by mainViewModel.pendingUnlock.collectAsStateWithLifecycle()

    // Gate first-time or incomplete profiles behind ProfileOnboardingScreen
    when (val pState = profileState) {
        is DataState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text("Loading your Japanese academy profile...", style = MaterialTheme.typography.bodyMedium)
                }
            }
            return
        }
        is DataState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Could not load learner profile", style = MaterialTheme.typography.titleMedium)
                    Text(pState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = {
                        signOutUser(credentialManager, authScope, onSignedOut)
                    }) {
                        Text("Sign Out & Try Again")
                    }
                }
            }
            return
        }
        is DataState.Success -> {
            val loadedProfile = pState.data
            val needsOnboarding = loadedProfile == null ||
                !loadedProfile.profileCompleted ||
                loadedProfile.dateOfBirth.isNullOrBlank()
            if (needsOnboarding) {
                ProfileOnboardingScreen(
                    initialDisplayName = loadedProfile?.displayName.orEmpty(),
                    isSaving = isSavingOnboarding,
                    errorMessage = onboardingError,
                    onSubmitProfile = { name, dobIso, birthYear, minor, lang, exp, goal ->
                        mainViewModel.completeProfileOnboarding(
                            displayName = name,
                            dobIso = dobIso,
                            birthYear = birthYear,
                            minorAccount = minor,
                            learningLanguage = lang,
                            experienceLevel = exp,
                            dailyGoalMinutes = goal
                        )
                    },
                    onSignOutClick = {
                        signOutUser(credentialManager, authScope, onSignedOut)
                    }
                )
                return
            }
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    val profile = (profileState as? DataState.Success)?.data ?: mainViewModel.currentProfile()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(profile.minorAccount) {
        worldChatViewModel.syncProfileSafety(profile.minorAccount)
    }

    LaunchedEffect(statusBanner) {
        val message = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        mainViewModel.clearStatusBanner()
    }

    LaunchedEffect(worldChatBanner) {
        val message = worldChatBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        worldChatViewModel.clearBanner()
    }

    fun navigateTo(route: String) {
        if (route == currentRoute) return
        if (route in topLevelRoutes) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    val screenTitle = when {
        currentRoute == "home" -> "Japanese Master AI"
        currentRoute == "learn" -> "Learn Japanese"
        currentRoute == "adventure" -> "Adventure World"
        currentRoute == "sensei" -> "AI Sensei"
        currentRoute == "rewards" -> "Sakura Rewards"
        currentRoute == "world_chat" -> "World Chat"
        currentRoute == "create_community" -> "Create Community"
        currentRoute.startsWith("community_room") -> "Study Room"
        currentRoute == "hiragana" -> "Hiragana Academy"
        currentRoute == "katakana" -> "Katakana Academy"
        currentRoute == "kanji" -> "Kanji Academy"
        currentRoute == "grammar" -> "Grammar Academy"
        currentRoute == "vocabulary" -> "Dictionary"
        currentRoute == "speaking" -> "Speaking Practice"
        currentRoute == "listening" -> "Listening Practice"
        currentRoute == "reading" -> "Reading Practice"
        currentRoute == "writing" -> "Writing Studio"
        currentRoute == "jlpt" -> "JLPT Preparation"
        currentRoute == "revision" -> "Revision Center"
        currentRoute == "profile" -> "Learner Profile"
        currentRoute == "settings" -> "Settings"
        currentRoute == "downloads" -> "Offline Manager"
        else -> "Japanese Master AI"
    }

    pendingUnlock?.let { pending ->
        CoinUnlockConfirmationDialog(
            pending = pending,
            currentBalance = profile.sakuraCoins,
            onConfirm = { mainViewModel.confirmUnlockPendingLesson() },
            onDismiss = { mainViewModel.dismissUnlockDialog() },
            onGoToRewardCenter = { navigateTo("rewards") }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                AcademyTopBar(
                    title = screenTitle,
                    profile = profile,
                    isOnline = isOnline,
                    showBack = currentRoute !in topLevelRoutes,
                    onBack = { navController.popBackStack() },
                    onCoinClick = { navigateTo("rewards") }
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        topLevelDestinations.forEach { dest ->
                            NavigationBarItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateTo(dest.route) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_tab_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        topLevelDestinations.forEach { dest ->
                            NavigationRailItem(
                                selected = currentRoute == dest.route,
                                onClick = { navigateTo(dest.route) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    OfflineStatusStrip(isOnline = isOnline)
                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = "home"
                        ) {
                            composable("home") {
                                HomeDashboardScreen(
                                    viewModel = mainViewModel,
                                    onNavigate = { navigateTo(it) }
                                )
                            }
                            composable("learn") {
                                LearnHubScreen(
                                    viewModel = mainViewModel,
                                    onNavigate = { navigateTo(it) }
                                )
                            }
                            composable("adventure") {
                                AdventureWorldScreen(
                                    viewModel = mainViewModel,
                                    onNavigate = { navigateTo(it) }
                                )
                            }
                            composable("sensei") {
                                SenseiChatScreen(
                                    mainViewModel = mainViewModel,
                                    senseiViewModel = senseiViewModel
                                )
                            }
                            composable("rewards") {
                                RewardCenterScreen(viewModel = mainViewModel)
                            }
                            composable("hiragana") {
                                KanaAcademyScreen(isHiragana = true, viewModel = mainViewModel)
                            }
                            composable("katakana") {
                                KanaAcademyScreen(isHiragana = false, viewModel = mainViewModel)
                            }
                            composable("kanji") {
                                KanjiAcademyScreen(viewModel = mainViewModel)
                            }
                            composable("grammar") {
                                GrammarAcademyScreen(viewModel = mainViewModel)
                            }
                            composable("vocabulary") {
                                VocabularyDictionaryScreen(viewModel = mainViewModel)
                            }
                            composable("speaking") {
                                SpeakingPracticeScreen(viewModel = mainViewModel)
                            }
                            composable("listening") {
                                ListeningPracticeScreen(viewModel = mainViewModel)
                            }
                            composable("reading") {
                                ReadingPracticeScreen(viewModel = mainViewModel)
                            }
                            composable("writing") {
                                WritingPracticeScreen(viewModel = mainViewModel)
                            }
                            composable("jlpt") {
                                JlptPrepScreen(viewModel = mainViewModel)
                            }
                            composable("revision") {
                                RevisionCenterScreen(viewModel = mainViewModel)
                            }
                            composable("profile") {
                                ProfileScreen(
                                    viewModel = mainViewModel,
                                    onNavigate = { navigateTo(it) },
                                    onSignedOut = onSignedOut
                                )
                            }
                            composable("settings") {
                                SettingsScreen(viewModel = mainViewModel)
                            }
                            composable("downloads") {
                                OfflineDownloadManagerScreen(viewModel = mainViewModel)
                            }
                            composable("world_chat") {
                                WorldChatMainScreen(
                                    mainViewModel = mainViewModel,
                                    worldChatViewModel = worldChatViewModel,
                                    onOpenCreateCommunity = { navigateTo("create_community") },
                                    onOpenCommunityRoom = { cid -> navigateTo("community_room/$cid") }
                                )
                            }
                            composable("create_community") {
                                CreateCommunityScreen(
                                    mainViewModel = mainViewModel,
                                    worldChatViewModel = worldChatViewModel,
                                    onCommunityCreated = { cid ->
                                        navController.navigate("community_room/$cid") {
                                            popUpTo("create_community") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(
                                route = "community_room/{communityId}",
                                arguments = listOf(navArgument("communityId") { type = NavType.StringType })
                            ) { entry ->
                                val cid = entry.arguments?.getString("communityId").orEmpty()
                                CommunityChatRoomScreen(
                                    communityId = cid,
                                    mainViewModel = mainViewModel,
                                    worldChatViewModel = worldChatViewModel,
                                    onExitRoom = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
