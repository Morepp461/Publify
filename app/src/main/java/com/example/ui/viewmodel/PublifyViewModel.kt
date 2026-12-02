package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiQuotaDecision
import com.example.data.ai.AiStreamEvent
import com.example.data.ai.PublifyAiProvider
import com.example.data.ai.StructuredCaptionSuggestion
import com.example.data.model.AiUsageLog
import com.example.data.model.AutomationWorkflow
import com.example.data.model.Brand
import com.example.data.model.Campaign
import com.example.data.model.ContentPost
import com.example.data.model.InboxItem
import com.example.data.model.PlanTier
import com.example.data.model.PostStatus
import com.example.data.model.Project
import com.example.data.model.ProjectTask
import com.example.data.model.ReportRecord
import com.example.data.model.SocialAccount
import com.example.data.model.SocialAccountStatus
import com.example.data.model.UserProfile
import com.example.data.model.Workspace
import com.example.data.model.WorkspaceMember
import com.example.data.model.WorkspaceNotification
import com.example.data.model.WorkspaceRole
import com.example.data.preferences.LocalUiPreferences
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.PublifyRepository
import com.example.ui.theme.ThemeMode
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class PublifyWorkspaceData(
    val userProfile: UserProfile? = null,
    val workspaces: List<Workspace> = emptyList(),
    val activeWorkspace: Workspace? = null,
    val brands: List<Brand> = emptyList(),
    val members: List<WorkspaceMember> = emptyList(),
    val socialAccounts: List<SocialAccount> = emptyList(),
    val posts: List<ContentPost> = emptyList(),
    val projects: List<Project> = emptyList(),
    val tasks: List<ProjectTask> = emptyList(),
    val campaigns: List<Campaign> = emptyList(),
    val inboxItems: List<InboxItem> = emptyList(),
    val automations: List<AutomationWorkflow> = emptyList(),
    val aiLogs: List<AiUsageLog> = emptyList(),
    val notifications: List<WorkspaceNotification> = emptyList(),
    val reports: List<ReportRecord> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class PublifyViewModel(
    private val repository: PublifyRepository,
    private val aiProvider: PublifyAiProvider,
    private val prefsStore: UserPreferencesStore,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedWorkspaceId = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _composerCaptionSuggestion = MutableStateFlow<StructuredCaptionSuggestion?>(null)
    val composerCaptionSuggestion: StateFlow<StructuredCaptionSuggestion?> = _composerCaptionSuggestion.asStateFlow()

    private val _isComposerAiLoading = MutableStateFlow(false)
    val isComposerAiLoading: StateFlow<Boolean> = _isComposerAiLoading.asStateFlow()

    val uiPreferences: StateFlow<LocalUiPreferences> = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalUiPreferences())

    private fun <T> Flow<T>.unwrapFirestoreErrors(fallbackMsg: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(UiState.Error(root.message ?: fallbackMsg))
            }

    private val userProfileFlow = repository.observeUserProfile(currentUserId)
    private val workspacesFlow = repository.observeWorkspaces()

    private val activeWorkspaceFlow: Flow<Pair<List<Workspace>, Workspace?>> = combine(
        workspacesFlow,
        userProfileFlow,
        _selectedWorkspaceId
    ) { workspaces, profile, selectedId ->
        val resolved = workspaces.firstOrNull { it.id == selectedId }
            ?: workspaces.firstOrNull { it.id == profile?.activeWorkspaceId }
            ?: workspaces.firstOrNull()
        workspaces to resolved
    }

    val workspaceUiState: StateFlow<UiState<PublifyWorkspaceData>> = activeWorkspaceFlow
        .flatMapLatest { (workspaces, activeWs) ->
            if (activeWs == null) {
                userProfileFlow.map { profile ->
                    PublifyWorkspaceData(userProfile = profile, workspaces = workspaces, activeWorkspace = null)
                }
            } else {
                val wsId = activeWs.id
                val coreFlow = combine(
                    userProfileFlow,
                    repository.observeBrands(wsId),
                    repository.observeMembers(wsId),
                    repository.observeSocialAccounts(wsId),
                    repository.observePosts(wsId)
                ) { profile, brands, members, accounts, posts ->
                    PublifyWorkspaceData(
                        userProfile = profile,
                        workspaces = workspaces,
                        activeWorkspace = activeWs,
                        brands = brands,
                        members = members,
                        socialAccounts = accounts,
                        posts = posts
                    )
                }
                val opsFlow = combine(
                    repository.observeProjects(wsId),
                    repository.observeTasks(wsId),
                    repository.observeCampaigns(wsId),
                    repository.observeInboxItems(wsId),
                    repository.observeAutomations(wsId)
                ) { projects, tasks, campaigns, inbox, automations ->
                    arrayOf(projects, tasks, campaigns, inbox, automations)
                }
                val metaFlow = combine(
                    repository.observeAiLogs(wsId),
                    repository.observeNotifications(wsId),
                    repository.observeReports(wsId)
                ) { aiLogs, notifications, reports ->
                    Triple(aiLogs, notifications, reports)
                }
                combine(coreFlow, opsFlow, metaFlow) { core, ops, meta ->
                    @Suppress("UNCHECKED_CAST")
                    core.copy(
                        projects = ops[0] as List<Project>,
                        tasks = ops[1] as List<ProjectTask>,
                        campaigns = ops[2] as List<Campaign>,
                        inboxItems = ops[3] as List<InboxItem>,
                        automations = ops[4] as List<AutomationWorkflow>,
                        aiLogs = meta.first,
                        notifications = meta.second,
                        reports = meta.third
                    )
                }
            }
        }
        .unwrapFirestoreErrors("Failed to sync workspace data")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null && user.uid == currentUserId) {
                repository.ensureUserAndDefaultWorkspace(user)
                    .onSuccess { wsId ->
                        if (_selectedWorkspaceId.value == null) {
                            _selectedWorkspaceId.value = wsId
                        }
                    }
                    .onFailure { err ->
                        _statusMessage.value = err.localizedMessage ?: "Failed to initialize workspace."
                    }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun selectWorkspace(workspaceId: String) {
        _selectedWorkspaceId.value = workspaceId
        viewModelScope.launch {
            repository.updateUserSettings(activeWorkspaceId = workspaceId)
        }
    }

    fun createWorkspace(name: String, agencyMode: Boolean, planTier: PlanTier) {
        viewModelScope.launch {
            repository.createWorkspace(name, agencyMode, planTier)
                .onSuccess { wsId ->
                    _selectedWorkspaceId.value = wsId
                    _statusMessage.value = "Workspace \"$name\" created."
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to create workspace." }
        }
    }

    fun setTheme(presetId: String, mode: ThemeMode) {
        viewModelScope.launch {
            prefsStore.setTheme(presetId, mode)
            repository.updateUserSettings(themeId = presetId, themeMode = mode.name)
        }
    }

    fun setLanguage(languageCode: String) {
        viewModelScope.launch {
            prefsStore.setLanguage(languageCode)
            repository.updateUserSettings(languageCode = languageCode)
        }
    }

    fun setDashboardWidgets(revenue: Boolean, pipeline: Boolean, aiQuota: Boolean) {
        viewModelScope.launch {
            prefsStore.setDashboardWidgets(revenue, pipeline, aiQuota)
        }
    }

    fun updateNotificationPrefs(approvals: Boolean, publishing: Boolean, aiThreshold: Boolean) {
        viewModelScope.launch {
            repository.updateUserSettings(
                notifyApprovals = approvals,
                notifyPublishing = publishing,
                notifyAiThreshold = aiThreshold
            ).onSuccess {
                _statusMessage.value = "Notification preferences saved."
            }
        }
    }

    fun updateSubscriptionAndPayg(
        workspace: Workspace,
        planTier: PlanTier,
        proTrialActive: Boolean,
        billingCurrency: String,
        paygEnabled: Boolean,
        paygCapIdr: Long
    ) {
        viewModelScope.launch {
            repository.updateWorkspacePlanAndPayg(
                workspaceId = workspace.id,
                planTier = planTier,
                proTrialActive = proTrialActive,
                billingCurrency = billingCurrency,
                paygEnabled = paygEnabled,
                paygCapIdr = paygCapIdr
            ).onSuccess {
                _statusMessage.value = "Workspace plan updated to ${planTier.displayName}."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Subscription update failed."
            }
        }
    }

    fun createBrand(workspace: Workspace, name: String, description: String?, hashtags: String?, colorHex: String?) {
        viewModelScope.launch {
            repository.createBrand(workspace, name, description, hashtags, colorHex)
                .onSuccess { _statusMessage.value = "Brand \"$name\" added." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to add brand." }
        }
    }

    fun inviteMember(workspace: Workspace, currentMemberCount: Int, email: String, displayName: String, role: WorkspaceRole) {
        viewModelScope.launch {
            repository.inviteMember(workspace, currentMemberCount, email, displayName, role)
                .onSuccess { _statusMessage.value = "Invitation created for $email." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Invitation failed." }
        }
    }

    fun removeMember(workspaceId: String, memberId: String) {
        viewModelScope.launch {
            repository.removeMember(workspaceId, memberId)
                .onSuccess { _statusMessage.value = "Member removed." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to remove member." }
        }
    }

    fun connectSocialAccount(
        workspace: Workspace,
        currentAccountCount: Int,
        brandId: String,
        platformName: String,
        handle: String,
        displayName: String
    ) {
        viewModelScope.launch {
            repository.connectSocialAccount(workspace, currentAccountCount, brandId, platformName, handle, displayName)
                .onSuccess { _statusMessage.value = "$platformName ($handle) added. Complete OAuth/App Review to enable live token sync." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to add social channel." }
        }
    }

    fun updateSocialAccountStatus(workspaceId: String, accountId: String, status: SocialAccountStatus) {
        viewModelScope.launch {
            repository.updateSocialAccountStatus(workspaceId, accountId, status)
                .onSuccess { _statusMessage.value = "Channel status set to ${status.label}." }
        }
    }

    fun saveContentPost(
        workspace: Workspace,
        brandId: String,
        title: String,
        caption: String,
        hashtags: String?,
        mediaSource: String,
        mediaSummary: String?,
        destinations: List<String>,
        contentType: String,
        status: PostStatus,
        scheduledEpochMs: Long,
        campaignId: String?,
        locationTag: String?
    ) {
        viewModelScope.launch {
            repository.saveContentPost(
                workspace, brandId, title, caption, hashtags, mediaSource, mediaSummary,
                destinations, contentType, status, scheduledEpochMs, campaignId, locationTag
            ).onSuccess {
                _statusMessage.value = "Post \"${title.trim()}\" saved as ${status.label}."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to save post."
            }
        }
    }

    fun updatePostStatus(workspace: Workspace, postId: String, newStatus: PostStatus, note: String? = null) {
        viewModelScope.launch {
            repository.updatePostApprovalOrStatus(workspace, postId, newStatus, note)
                .onSuccess { _statusMessage.value = "Post updated to ${newStatus.label}." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update post." }
        }
    }

    fun retryFailedPost(workspaceId: String, post: ContentPost) {
        viewModelScope.launch {
            repository.retryFailedPost(workspaceId, post)
                .onSuccess { _statusMessage.value = "Post queued for retry (#${post.retryCount + 1})." }
        }
    }

    fun createProject(workspace: Workspace, brandId: String, name: String, description: String?, dueEpochMs: Long) {
        viewModelScope.launch {
            repository.createProject(workspace, brandId, name, description, dueEpochMs)
                .onSuccess { _statusMessage.value = "Project \"$name\" created." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to create project." }
        }
    }

    fun createTask(
        workspace: Workspace,
        projectId: String,
        title: String,
        description: String?,
        assigneeName: String,
        priority: String,
        dueEpochMs: Long,
        checklistTotal: Long,
        linkedPostId: String?
    ) {
        viewModelScope.launch {
            repository.createTask(workspace, projectId, title, description, assigneeName, priority, dueEpochMs, checklistTotal, linkedPostId)
                .onSuccess { _statusMessage.value = "Task \"$title\" created." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to create task." }
        }
    }

    fun updateTaskStatus(workspaceId: String, taskId: String, status: String, checklistDone: Long? = null) {
        viewModelScope.launch {
            repository.updateTaskStatus(workspaceId, taskId, status, checklistDone)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update task." }
        }
    }

    fun createCampaign(
        workspace: Workspace,
        brandId: String,
        name: String,
        objective: String,
        targetAudience: String?,
        budgetIdr: Long,
        platforms: List<String>
    ) {
        viewModelScope.launch {
            repository.createCampaign(workspace, brandId, name, objective, targetAudience, budgetIdr, platforms)
                .onSuccess { _statusMessage.value = "Campaign \"$name\" launched." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to create campaign." }
        }
    }

    fun addListeningItemAndAnalyze(
        workspace: Workspace,
        platform: String,
        sourceType: String,
        authorHandle: String,
        content: String,
        keyword: String?
    ) {
        viewModelScope.launch {
            val sentimentRes = aiProvider.classifySentiment(content)
            val sentiment = sentimentRes.getOrNull()?.sentiment ?: "NEUTRAL"
            val confidence = sentimentRes.getOrNull()?.confidence ?: 0.5
            repository.addListeningOrInboxNote(
                workspace, platform, sourceType, authorHandle, content, sentiment, confidence, keyword
            ).onSuccess {
                _statusMessage.value = "Interaction logged (AI sentiment: $sentiment)."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to log interaction."
            }
        }
    }

    fun markInboxItemRead(workspaceId: String, itemId: String, unread: Boolean) {
        viewModelScope.launch {
            repository.markInboxItemRead(workspaceId, itemId, unread)
        }
    }

    fun createAutomation(workspace: Workspace, name: String, trigger: String, condition: String, action: String) {
        viewModelScope.launch {
            repository.createAutomation(workspace, name, trigger, condition, action)
                .onSuccess { _statusMessage.value = "Automation \"$name\" enabled." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to create automation." }
        }
    }

    fun toggleAutomation(workspaceId: String, automationId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleAutomation(workspaceId, automationId, enabled)
        }
    }

    fun markNotificationRead(workspaceId: String, notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(workspaceId, notifId)
        }
    }

    // --- AI ASSISTANT & COMPOSER AI ---
    fun runAiAssistant(
        workspace: Workspace,
        prompt: String,
        requestType: String,
        preferPaidModel: Boolean
    ) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            val decision = aiProvider.evaluateQuota(workspace, preferPaidModel)
            if (decision is AiQuotaDecision.Blocked) {
                _aiState.value = AiUiState.Error(decision.reason)
                repository.recordAiUsage(
                    workspace = workspace,
                    provider = "Firebase AI Logic",
                    model = "gemini-3.8-flash",
                    requestType = requestType,
                    promptSummary = prompt,
                    estimatedTokens = 0L,
                    estimatedCostIdr = 0L,
                    outcome = "BLOCKED_QUOTA",
                    consumeFreeQuota = false,
                    chargePayg = false
                )
                return@launch
            }
            val allowed = decision as AiQuotaDecision.Allowed
            _aiState.value = AiUiState.Loading
            try {
                aiProvider.streamMarketingAssistant(prompt, allowed.modelId).collect { event ->
                    when (event) {
                        is AiStreamEvent.Chunk -> _aiState.value = AiUiState.Streaming(event.accumulated)
                        is AiStreamEvent.Completed -> {
                            _aiState.value = AiUiState.Success(event.fullText)
                            repository.recordAiUsage(
                                workspace = workspace,
                                provider = "Firebase AI Logic",
                                model = event.modelUsed,
                                requestType = requestType,
                                promptSummary = prompt,
                                estimatedTokens = event.estimatedTokens,
                                estimatedCostIdr = allowed.estimatedCostIdr,
                                outcome = "SUCCESS",
                                consumeFreeQuota = !allowed.isPaidPayg,
                                chargePayg = allowed.isPaidPayg
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "AI Assistant request failed.")
                repository.recordAiUsage(
                    workspace = workspace,
                    provider = "Firebase AI Logic",
                    model = allowed.modelId,
                    requestType = requestType,
                    promptSummary = prompt,
                    estimatedTokens = 0L,
                    estimatedCostIdr = 0L,
                    outcome = "ERROR",
                    consumeFreeQuota = false,
                    chargePayg = false
                )
            }
        }
    }

    fun generateComposerCaption(
        workspace: Workspace,
        topic: String,
        platforms: List<String>,
        tone: String,
        languageCode: String
    ) {
        viewModelScope.launch {
            val decision = aiProvider.evaluateQuota(workspace, preferPaidModel = false)
            if (decision is AiQuotaDecision.Blocked) {
                _statusMessage.value = decision.reason
                return@launch
            }
            val allowed = decision as AiQuotaDecision.Allowed
            _isComposerAiLoading.value = true
            val res = aiProvider.generateStructuredCaption(topic, platforms, tone, languageCode, allowed.modelId)
            _isComposerAiLoading.value = false
            res.onSuccess { suggestion ->
                _composerCaptionSuggestion.value = suggestion
                repository.recordAiUsage(
                    workspace = workspace,
                    provider = "Firebase AI Logic",
                    model = allowed.modelId,
                    requestType = "CAPTION_GENERATION",
                    promptSummary = topic,
                    estimatedTokens = ((topic.length + suggestion.caption.length) / 4L).coerceAtLeast(10L),
                    estimatedCostIdr = 0L,
                    outcome = "SUCCESS",
                    consumeFreeQuota = true,
                    chargePayg = false
                )
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "AI caption generation failed."
            }
        }
    }

    fun clearComposerSuggestion() {
        _composerCaptionSuggestion.value = null
    }

    // --- REPORT EXPORT (CSV / PDF) ---
    fun exportAndSaveReport(
        context: Context,
        workspace: Workspace,
        posts: List<ContentPost>,
        campaigns: List<Campaign>,
        accounts: List<SocialAccount>,
        dateRange: String,
        format: String
    ) {
        viewModelScope.launch {
            val title = "${workspace.name} Marketing Report ($dateRange)"
            val publishedCount = posts.count { it.status == PostStatus.PUBLISHED.name }
            val scheduledCount = posts.count { it.status == PostStatus.SCHEDULED.name }
            val totalReach = campaigns.sumOf { it.reach }
            val summary = "Published: $publishedCount | Scheduled: $scheduledCount | Connected Channels: ${accounts.size} | Campaign Reach: $totalReach"

            repository.saveReportRecord(
                workspace = workspace,
                title = title,
                scope = if (workspace.agencyMode) "Agency Client" else "Workspace",
                dateRange = dateRange,
                format = format,
                summary = summary
            )

            try {
                val dir = File(context.cacheDir, "reports").apply { mkdirs() }
                val safeName = "publify_report_${System.currentTimeMillis()}"
                val file = if (format == "PDF") {
                    File(dir, "$safeName.pdf").also { outFile ->
                        val doc = PdfDocument()
                        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                        val page = doc.startPage(pageInfo)
                        val canvas = page.canvas
                        val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true }
                        val bodyPaint = Paint().apply { textSize = 12f }
                        canvas.drawText("PUBLIFY REPORT", 40f, 50f, titlePaint)
                        canvas.drawText("Workspace: ${workspace.name}", 40f, 82f, bodyPaint)
                        canvas.drawText("Date Range: $dateRange", 40f, 102f, bodyPaint)
                        canvas.drawText("Summary: $summary", 40f, 130f, bodyPaint)
                        var y = 165f
                        posts.take(20).forEach { post ->
                            canvas.drawText("• [${post.status}] ${post.title} (${post.destinations.joinToString(",")})", 40f, y, bodyPaint)
                            y += 20f
                        }
                        doc.finishPage(page)
                        FileOutputStream(outFile).use { doc.writeTo(it) }
                        doc.close()
                    }
                } else {
                    File(dir, "$safeName.csv").also { outFile ->
                        val csv = buildString {
                            appendLine("Title,Status,Type,Destinations,ScheduledEpochMs")
                            posts.forEach { p ->
                                val cleanTitle = p.title.replace("\"", "\"\"")
                                appendLine("\"$cleanTitle\",${p.status},${p.contentType},\"${p.destinations.joinToString("|")}\",${p.scheduledEpochMs}")
                            }
                        }
                        outFile.writeText(csv)
                    }
                }

                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val mimeType = if (format == "PDF") "application/pdf" else "text/csv"
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Export $format Report"))
                _statusMessage.value = "$format report saved and ready to share."
            } catch (e: Exception) {
                _statusMessage.value = "Report logged in Firestore. Local share: ${e.localizedMessage}"
            }
        }
    }
}
