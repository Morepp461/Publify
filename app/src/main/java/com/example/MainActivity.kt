package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.FirebaseGeminiAiService
import com.example.data.ai.configureAppCheck
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.PublifyRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOut
import com.example.ui.components.WorkspaceSwitcherSheet
import com.example.ui.l10n.PublifyL10n
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AutomationsScreen
import com.example.ui.screens.BillingPaygScreen
import com.example.ui.screens.ChannelsTeamScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.PublishScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SuperAdminScreen
import com.example.ui.theme.PublifyTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.PublifyViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            PublifyRoot()
        }
    }
}

@Composable
fun PublifyRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsStore = remember(context) { UserPreferencesStore(context.applicationContext) }
    val localPrefs by prefsStore.preferencesFlow.collectAsStateWithLifecycle(
        initialValue = com.example.data.preferences.LocalUiPreferences()
    )
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    PublifyTheme(
        themePresetId = localPrefs.themePresetId,
        themeMode = localPrefs.themeMode
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    languageCode = localPrefs.languageCode,
                    onLanguageChange = { code ->
                        scope.launch { prefsStore.setLanguage(code) }
                    },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            } else {
                key(user.uid) {
                    PublifyAuthenticatedApp(
                        currentUserId = user.uid,
                        prefsStore = prefsStore,
                        onSignOut = {
                            signOut(credentialManager, scope) {
                                currentUser = null
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PublifyAuthenticatedApp(
    currentUserId: String,
    prefsStore: UserPreferencesStore,
    onSignOut: () -> Unit
) {
    val viewModel: PublifyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PublifyViewModel(
                    repository = PublifyRepository(db),
                    aiProvider = FirebaseGeminiAiService(),
                    prefsStore = prefsStore,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val workspaceUiState by viewModel.workspaceUiState.collectAsStateWithLifecycle()
    val prefs by viewModel.uiPreferences.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val composerSuggestion by viewModel.composerCaptionSuggestion.collectAsStateWithLifecycle()
    val isComposerAiLoading by viewModel.isComposerAiLoading.collectAsStateWithLifecycle()

    val strings = remember(prefs.languageCode) { PublifyL10n.strings(prefs.languageCode) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            snackbarHostState.showSnackbar(statusMessage!!)
            viewModel.clearStatusMessage()
        }
    }

    var activeTab by remember { mutableStateOf("DASHBOARD") }
    var activeSubScreen by remember { mutableStateOf<String?>(null) }
    var showWorkspaceSheet by remember { mutableStateOf(false) }

    when (val state = workspaceUiState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Unable to sync workspace", style = MaterialTheme.typography.titleMedium)
                    Text(
                        state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Button(onClick = onSignOut) {
                        Text(strings.signOutLabel)
                    }
                }
            }
        }
        is UiState.Success -> {
            val data = state.data
            if (activeSubScreen != null) {
                when (activeSubScreen) {
                    "AI_ASSISTANT" -> AiAssistantScreen(
                        data = data,
                        aiState = aiState,
                        onRunPrompt = viewModel::runAiAssistant,
                        onBack = { activeSubScreen = null }
                    )
                    "INBOX" -> InboxScreen(
                        data = data,
                        strings = strings,
                        onAddListeningAndAnalyze = viewModel::addListeningItemAndAnalyze,
                        onMarkRead = viewModel::markInboxItemRead,
                        onBack = { activeSubScreen = null }
                    )
                    "CHANNELS_TEAM" -> ChannelsTeamScreen(
                        data = data,
                        onConnectAccount = viewModel::connectSocialAccount,
                        onUpdateAccountStatus = viewModel::updateSocialAccountStatus,
                        onCreateBrand = viewModel::createBrand,
                        onInviteMember = viewModel::inviteMember,
                        onRemoveMember = viewModel::removeMember,
                        onBack = { activeSubScreen = null }
                    )
                    "AUTOMATIONS" -> AutomationsScreen(
                        data = data,
                        onCreateAutomation = viewModel::createAutomation,
                        onToggleAutomation = viewModel::toggleAutomation,
                        onBack = { activeSubScreen = null }
                    )
                    "BILLING" -> BillingPaygScreen(
                        data = data,
                        onUpdatePlanAndPayg = viewModel::updateSubscriptionAndPayg,
                        onBack = { activeSubScreen = null }
                    )
                    "NOTIFICATIONS" -> NotificationsScreen(
                        data = data,
                        onMarkRead = viewModel::markNotificationRead,
                        onBack = { activeSubScreen = null }
                    )
                    "SETTINGS" -> SettingsScreen(
                        data = data,
                        prefs = prefs,
                        onSelectTheme = { presetId: String, mode: ThemeMode -> viewModel.setTheme(presetId, mode) },
                        onSelectLanguage = viewModel::setLanguage,
                        onUpdateWidgets = viewModel::setDashboardWidgets,
                        onSignOut = onSignOut,
                        onBack = { activeSubScreen = null }
                    )
                    "SUPER_ADMIN" -> SuperAdminScreen(
                        data = data,
                        onBack = { activeSubScreen = null }
                    )
                }
            } else {
                val navItems = listOf(
                    Triple("DASHBOARD", strings.navDashboard, Icons.Default.Dashboard),
                    Triple("PUBLISH", strings.navPublish, Icons.Default.ScheduleSend),
                    Triple("PROJECTS", strings.navProjects, Icons.Default.FolderOpen),
                    Triple("ANALYTICS", strings.navAnalytics, Icons.Default.Analytics),
                    Triple("MORE", strings.navMore, Icons.Default.Menu)
                )

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 840.dp
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar {
                                    navItems.forEach { (key, label, icon) ->
                                        NavigationBarItem(
                                            selected = activeTab == key,
                                            onClick = { activeTab = key },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("nav_${key.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            if (useRail) {
                                NavigationRail {
                                    navItems.forEach { (key, label, icon) ->
                                        NavigationRailItem(
                                            selected = activeTab == key,
                                            onClick = { activeTab = key },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(modifier = Modifier.fillMaxSize().widthIn(max = 960.dp)) {
                                    when (activeTab) {
                                        "DASHBOARD" -> DashboardScreen(
                                            data = data,
                                            prefs = prefs,
                                            strings = strings,
                                            onOpenWorkspaceSwitcher = { showWorkspaceSheet = true },
                                            onNavigateTab = { activeTab = it },
                                            onOpenSubScreen = { activeSubScreen = it }
                                        )
                                        "PUBLISH" -> PublishScreen(
                                            data = data,
                                            strings = strings,
                                            languageCode = prefs.languageCode,
                                            aiCaptionSuggestion = composerSuggestion,
                                            isAiLoading = isComposerAiLoading,
                                            onRequestAiCaption = { topic, platforms, tone, lang ->
                                                data.activeWorkspace?.let { ws ->
                                                    viewModel.generateComposerCaption(ws, topic, platforms, tone, lang)
                                                }
                                            },
                                            onConsumeSuggestion = viewModel::clearComposerSuggestion,
                                            onSavePost = viewModel::saveContentPost,
                                            onUpdatePostStatus = viewModel::updatePostStatus,
                                            onRetryPost = viewModel::retryFailedPost
                                        )
                                        "PROJECTS" -> ProjectsScreen(
                                            data = data,
                                            onCreateProject = viewModel::createProject,
                                            onCreateTask = viewModel::createTask,
                                            onUpdateTaskStatus = viewModel::updateTaskStatus
                                        )
                                        "ANALYTICS" -> AnalyticsScreen(
                                            data = data,
                                            onCreateCampaign = viewModel::createCampaign,
                                            onExportReport = { ctx, ws, range, fmt ->
                                                viewModel.exportAndSaveReport(ctx, ws, data.posts, data.campaigns, data.socialAccounts, range, fmt)
                                            },
                                            onAskAiInsights = { prompt ->
                                                data.activeWorkspace?.let { ws ->
                                                    viewModel.runAiAssistant(ws, prompt, "ANALYTICS_SUMMARY", false)
                                                    activeSubScreen = "AI_ASSISTANT"
                                                }
                                            }
                                        )
                                        "MORE" -> MoreHubScreen(
                                            data = data,
                                            strings = strings,
                                            onOpenSubScreen = { activeSubScreen = it }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showWorkspaceSheet) {
                WorkspaceSwitcherSheet(
                    workspaces = data.workspaces,
                    activeWorkspaceId = data.activeWorkspace?.id,
                    onSelectWorkspace = viewModel::selectWorkspace,
                    onCreateWorkspace = viewModel::createWorkspace,
                    onDismiss = { showWorkspaceSheet = false }
                )
            }
        }
    }
}
