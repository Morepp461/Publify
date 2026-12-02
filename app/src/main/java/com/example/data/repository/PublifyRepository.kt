package com.example.data.repository

import android.content.Context
import com.example.R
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
import com.example.data.model.SocialPlatformRegistry
import com.example.data.model.UserProfile
import com.example.data.model.Workspace
import com.example.data.model.WorkspaceMember
import com.example.data.model.WorkspaceNotification
import com.example.data.model.WorkspaceRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PublifyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.handleStreamErrors(uid: String, path: String): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
    }

    // --- BOOTSTRAP USER & DEFAULT WORKSPACE ON SIGN-IN ---
    suspend fun ensureUserAndDefaultWorkspace(user: FirebaseUser): Result<String> {
        val uid = user.uid
        return try {
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val email = (user.email ?: "$uid@publify.app").take(254)
            val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: email.substringBefore("@")).take(100)
            val existingWorkspaceId = userSnap.getString("activeWorkspaceId")

            if (!userSnap.exists()) {
                val payload = buildMap<String, Any> {
                    put("uid", uid)
                    put("email", email)
                    put("displayName", displayName)
                    user.photoUrl?.toString()?.take(500)?.let { put("photoUrl", it) }
                    put("accountRole", "USER")
                    put("languageCode", "en")
                    put("themeId", "ocean_blue")
                    put("themeMode", "SYSTEM")
                    put("notifyApprovals", true)
                    put("notifyPublishing", true)
                    put("notifyAiThreshold", true)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.set(payload).await()
            }

            // Ensure at least one workspace exists for this user
            val workspacesSnap = db.collection("workspaces")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()

            val targetWorkspaceId = if (workspacesSnap.isEmpty) {
                val wsResult = createWorkspaceInternal(
                    uid = uid,
                    displayName = displayName,
                    email = email,
                    name = "$displayName Workspace",
                    agencyMode = false,
                    planTier = PlanTier.FREE
                )
                wsResult.getOrThrow()
            } else {
                val validExisting = workspacesSnap.documents.firstOrNull { it.id == existingWorkspaceId }?.id
                validExisting ?: workspacesSnap.documents.first().id
            }

            if (existingWorkspaceId != targetWorkspaceId) {
                userRef.update(
                    mapOf(
                        "activeWorkspaceId" to targetWorkspaceId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(targetWorkspaceId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    private suspend fun createWorkspaceInternal(
        uid: String,
        displayName: String,
        email: String,
        name: String,
        agencyMode: Boolean,
        planTier: PlanTier
    ): Result<String> {
        val wsRef = db.collection("workspaces").document()
        val wsId = wsRef.id
        val memberUids = listOf(uid)
        val wsPayload = mapOf(
            "ownerId" to uid,
            "name" to name.trim().take(80).ifEmpty { "Publify Workspace" },
            "agencyMode" to agencyMode,
            "planTier" to planTier.name,
            "proTrialActive" to (planTier == PlanTier.PRO),
            "billingCurrency" to "IDR",
            "maxMembers" to planTier.maxMembers,
            "socialAccountLimit" to planTier.socialAccountLimit,
            "scheduledPostQuota" to planTier.scheduledPostQuota,
            "aiQuotaLimit" to planTier.aiQuotaLimit,
            "aiQuotaUsed" to 0,
            "paygEnabled" to false,
            "paygCapIdr" to 0,
            "paygSpentIdr" to 0,
            "memberUids" to memberUids,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        wsRef.set(wsPayload).await()

        // Create Owner membership doc + Default Brand
        val memberRef = wsRef.collection("members").document(uid)
        memberRef.set(
            mapOf(
                "workspaceId" to wsId,
                "userId" to uid,
                "email" to email,
                "displayName" to displayName,
                "role" to WorkspaceRole.OWNER.name,
                "status" to "ACTIVE",
                "invitedBy" to uid,
                "memberUids" to memberUids,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        val brandRef = wsRef.collection("brands").document()
        brandRef.set(
            mapOf(
                "workspaceId" to wsId,
                "ownerId" to uid,
                "memberUids" to memberUids,
                "name" to "Primary Brand",
                "description" to "Default brand identity for $name",
                "defaultHashtags" to "#publify #digitalmarketing",
                "accentColorHex" to "#168BDB",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        return Result.success(wsId)
    }

    // --- REALTIME STREAMS ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    fun observeWorkspaces(): Flow<List<Workspace>> = flow {
        val uid = requireUserId()
        val path = "workspaces"
        emitAll(
            db.collection("workspaces")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Workspace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .handleStreamErrors(uid, path)
        )
    }

    fun observeAllWorkspacesForAdmin(): Flow<List<Workspace>> = flow {
        val uid = requireUserId()
        val path = "workspaces"
        emitAll(
            db.collection("workspaces")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Workspace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, path)
        )
    }

    private fun <T> observeWorkspaceSubcollection(
        workspaceId: String,
        subcollection: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "workspaces/$workspaceId/$subcollection"
        emitAll(
            db.collection("workspaces").document(workspaceId).collection(subcollection)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    fun observeMembers(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "members", WorkspaceMember::class.java)

    fun observeBrands(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "brands", Brand::class.java)

    fun observeSocialAccounts(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "social_accounts", SocialAccount::class.java)

    fun observePosts(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "posts", ContentPost::class.java)

    fun observeProjects(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "projects", Project::class.java)

    fun observeTasks(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "tasks", ProjectTask::class.java)

    fun observeCampaigns(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "campaigns", Campaign::class.java)

    fun observeInboxItems(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "inbox_items", InboxItem::class.java)

    fun observeAutomations(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "automations", AutomationWorkflow::class.java)

    fun observeAiLogs(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "ai_logs", AiUsageLog::class.java)

    fun observeNotifications(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "notifications", WorkspaceNotification::class.java)

    fun observeReports(workspaceId: String) =
        observeWorkspaceSubcollection(workspaceId, "reports", ReportRecord::class.java)

    // --- USER PREFERENCES & WORKSPACE MANAGEMENT ---
    suspend fun updateUserSettings(
        languageCode: String? = null,
        themeId: String? = null,
        themeMode: String? = null,
        activeWorkspaceId: String? = null,
        notifyApprovals: Boolean? = null,
        notifyPublishing: Boolean? = null,
        notifyAiThreshold: Boolean? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val verifiedUid = requireUserId()
            val updates = buildMap<String, Any> {
                languageCode?.let { put("languageCode", it) }
                themeId?.let { put("themeId", it) }
                themeMode?.let { put("themeMode", it) }
                activeWorkspaceId?.let { put("activeWorkspaceId", it) }
                notifyApprovals?.let { put("notifyApprovals", it) }
                notifyPublishing?.let { put("notifyPublishing", it) }
                notifyAiThreshold?.let { put("notifyAiThreshold", it) }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(verifiedUid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createWorkspace(
        name: String,
        agencyMode: Boolean,
        planTier: PlanTier
    ): Result<String> {
        val path = "workspaces"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser!!
            val email = (user.email ?: "$uid@publify.app").take(254)
            val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: email.substringBefore("@")).take(100)
            val result = createWorkspaceInternal(uid, displayName, email, name, agencyMode, planTier)
            result.onSuccess { wsId ->
                updateUserSettings(activeWorkspaceId = wsId)
            }
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWorkspacePlanAndPayg(
        workspaceId: String,
        planTier: PlanTier,
        proTrialActive: Boolean,
        billingCurrency: String,
        paygEnabled: Boolean,
        paygCapIdr: Long
    ): Result<Unit> {
        val path = "workspaces/$workspaceId"
        return try {
            requireUserId()
            val canPayg = planTier.supportsPayg && paygEnabled
            val updates = mapOf(
                "planTier" to planTier.name,
                "proTrialActive" to proTrialActive,
                "billingCurrency" to billingCurrency,
                "maxMembers" to planTier.maxMembers,
                "socialAccountLimit" to planTier.socialAccountLimit,
                "scheduledPostQuota" to planTier.scheduledPostQuota,
                "aiQuotaLimit" to planTier.aiQuotaLimit,
                "paygEnabled" to canPayg,
                "paygCapIdr" to if (canPayg) paygCapIdr.coerceAtLeast(0L) else 0L,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("workspaces").document(workspaceId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- BRANDS ---
    suspend fun createBrand(
        workspace: Workspace,
        name: String,
        description: String?,
        defaultHashtags: String?,
        accentColorHex: String?
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/brands"
        return try {
            val uid = requireUserId()
            require(name.isNotBlank()) { "Brand name cannot be empty." }
            val payload = buildMap<String, Any> {
                put("workspaceId", workspace.id)
                put("ownerId", uid)
                put("memberUids", workspace.memberUids.ifEmpty { listOf(uid) })
                put("name", name.trim().take(80))
                description?.takeIf { it.isNotBlank() }?.let { put("description", it.trim().take(400)) }
                defaultHashtags?.takeIf { it.isNotBlank() }?.let { put("defaultHashtags", it.trim().take(300)) }
                accentColorHex?.takeIf { it.isNotBlank() }?.let { put("accentColorHex", it.trim().take(12)) }
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("workspaces").document(workspace.id)
                .collection("brands").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- TEAM MEMBERS (Pro 7-member cap enforced) ---
    suspend fun inviteMember(
        workspace: Workspace,
        currentMemberCount: Int,
        email: String,
        displayName: String,
        role: WorkspaceRole
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/members"
        return try {
            val uid = requireUserId()
            require(email.contains("@") && email.length >= 3) { "Please enter a valid email address." }
            if (currentMemberCount >= workspace.maxMembers) {
                return Result.failure(
                    IllegalStateException(
                        "Plan limit reached: ${workspace.planTier} allows up to ${workspace.maxMembers} total members (1 owner + ${workspace.maxMembers - 1} invited)."
                    )
                )
            }
            val invitedUid = "invite_${email.lowercase().replace(Regex("[^a-z0-9]"), "_").take(40)}"
            val payload = mapOf(
                "workspaceId" to workspace.id,
                "userId" to invitedUid,
                "email" to email.trim().take(254),
                "displayName" to displayName.trim().take(100).ifEmpty { email.substringBefore("@") },
                "role" to role.name,
                "status" to "INVITED",
                "invitedBy" to uid,
                "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("workspaces").document(workspace.id)
                .collection("members").document(invitedUid).set(payload).await()

            createNotificationInternal(
                workspace = workspace,
                title = "Team invitation sent",
                body = "${email.trim()} invited as ${role.label}",
                category = "TEAM",
                deepLinkTab = "MORE"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeMember(workspaceId: String, memberId: String): Result<Unit> {
        val path = "workspaces/$workspaceId/members/$memberId"
        return try {
            requireUserId()
            db.collection("workspaces").document(workspaceId)
                .collection("members").document(memberId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- SOCIAL ACCOUNTS ---
    suspend fun connectSocialAccount(
        workspace: Workspace,
        currentAccountCount: Int,
        brandId: String,
        platformName: String,
        handle: String,
        displayName: String
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/social_accounts"
        return try {
            val uid = requireUserId()
            if (currentAccountCount >= workspace.socialAccountLimit) {
                return Result.failure(
                    IllegalStateException(
                        "Social account limit reached (${workspace.socialAccountLimit}) on ${workspace.planTier} plan."
                    )
                )
            }
            val spec = SocialPlatformRegistry.find(platformName)
            val cleanHandle = handle.trim().let { if (it.startsWith("@")) it else "@$it" }.take(100)
            val payload = mapOf(
                "workspaceId" to workspace.id,
                "ownerId" to uid,
                "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                "brandId" to brandId.ifBlank { "default" },
                "platform" to spec.name,
                "handle" to cleanHandle,
                "displayName" to displayName.trim().take(100).ifEmpty { cleanHandle },
                "connectionMode" to spec.defaultMode.name,
                "status" to SocialAccountStatus.PENDING_APPROVAL.name,
                "grantedScopes" to spec.requiredScopes.take(400),
                "followersCount" to 0L,
                "engagementRate" to 0.0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("workspaces").document(workspace.id)
                .collection("social_accounts").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSocialAccountStatus(
        workspaceId: String,
        accountId: String,
        status: SocialAccountStatus
    ): Result<Unit> {
        val path = "workspaces/$workspaceId/social_accounts/$accountId"
        return try {
            requireUserId()
            db.collection("workspaces").document(workspaceId)
                .collection("social_accounts").document(accountId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CONTENT COMPOSER, APPROVALS & SCHEDULING ---
    suspend fun saveContentPost(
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
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/posts"
        return try {
            val uid = requireUserId()
            require(title.isNotBlank()) { "Post title is required." }
            require(destinations.isNotEmpty()) { "Select at least one destination platform." }
            val payload = buildMap<String, Any> {
                put("workspaceId", workspace.id)
                put("ownerId", uid)
                put("authorId", uid)
                put("memberUids", workspace.memberUids.ifEmpty { listOf(uid) })
                put("brandId", brandId.ifBlank { "default" })
                put("title", title.trim().take(140))
                put("caption", caption.trim().take(5000))
                hashtags?.takeIf { it.isNotBlank() }?.let { put("hashtags", it.trim().take(500)) }
                put("mediaSource", mediaSource)
                mediaSummary?.takeIf { it.isNotBlank() }?.let { put("mediaSummary", it.trim().take(500)) }
                put("destinations", destinations.take(11))
                put("contentType", contentType)
                put("status", status.name)
                put("scheduledEpochMs", scheduledEpochMs.coerceAtLeast(0L))
                campaignId?.takeIf { it.isNotBlank() }?.let { put("campaignId", it) }
                locationTag?.takeIf { it.isNotBlank() }?.let { put("locationTag", it.trim().take(120)) }
                put("retryCount", 0L)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("workspaces").document(workspace.id)
                .collection("posts").document().set(payload).await()

            if (status == PostStatus.AWAITING_APPROVAL || status == PostStatus.SCHEDULED) {
                createNotificationInternal(
                    workspace = workspace,
                    title = if (status == PostStatus.AWAITING_APPROVAL) "Approval requested" else "Post scheduled",
                    body = "\"${title.trim().take(60)}\" for ${destinations.joinToString(", ")}",
                    category = "PUBLISHING",
                    deepLinkTab = "PUBLISH"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePostApprovalOrStatus(
        workspace: Workspace,
        postId: String,
        newStatus: PostStatus,
        approvalNote: String? = null
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/posts/$postId"
        return try {
            val uid = requireUserId()
            val updates = buildMap<String, Any> {
                put("status", newStatus.name)
                approvalNote?.takeIf { it.isNotBlank() }?.let { put("approvalNote", it.trim().take(500)) }
                if (newStatus == PostStatus.APPROVED) {
                    put("approvedBy", uid)
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("workspaces").document(workspace.id)
                .collection("posts").document(postId).update(updates).await()

            createNotificationInternal(
                workspace = workspace,
                title = "Post status: ${newStatus.label}",
                body = approvalNote?.takeIf { it.isNotBlank() } ?: "Post workflow updated.",
                category = "APPROVAL",
                deepLinkTab = "PUBLISH"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun retryFailedPost(workspaceId: String, post: ContentPost): Result<Unit> {
        val path = "workspaces/$workspaceId/posts/${post.id}"
        return try {
            requireUserId()
            db.collection("workspaces").document(workspaceId)
                .collection("posts").document(post.id)
                .update(
                    mapOf(
                        "status" to PostStatus.SCHEDULED.name,
                        "retryCount" to (post.retryCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PROJECTS & TASKS ---
    suspend fun createProject(
        workspace: Workspace,
        brandId: String,
        name: String,
        description: String?,
        dueEpochMs: Long
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/projects"
        return try {
            val uid = requireUserId()
            require(name.isNotBlank()) { "Project name is required." }
            val payload = buildMap<String, Any> {
                put("workspaceId", workspace.id)
                put("ownerId", uid)
                put("memberUids", workspace.memberUids.ifEmpty { listOf(uid) })
                put("brandId", brandId.ifBlank { "default" })
                put("name", name.trim().take(100))
                description?.takeIf { it.isNotBlank() }?.let { put("description", it.trim().take(500)) }
                put("status", "ACTIVE")
                put("dueEpochMs", dueEpochMs.coerceAtLeast(0L))
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("workspaces").document(workspace.id)
                .collection("projects").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createTask(
        workspace: Workspace,
        projectId: String,
        title: String,
        description: String?,
        assigneeName: String,
        priority: String,
        dueEpochMs: Long,
        checklistTotal: Long,
        linkedPostId: String?
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/tasks"
        return try {
            val uid = requireUserId()
            require(title.isNotBlank()) { "Task title is required." }
            val payload = buildMap<String, Any> {
                put("workspaceId", workspace.id)
                put("projectId", projectId)
                put("ownerId", uid)
                put("memberUids", workspace.memberUids.ifEmpty { listOf(uid) })
                put("title", title.trim().take(140))
                description?.takeIf { it.isNotBlank() }?.let { put("description", it.trim().take(600)) }
                put("assigneeName", assigneeName.trim().take(100).ifEmpty { "Unassigned" })
                put("priority", priority)
                put("status", "TODO")
                put("dueEpochMs", dueEpochMs.coerceAtLeast(0L))
                put("checklistDone", 0L)
                put("checklistTotal", checklistTotal.coerceAtLeast(0L))
                linkedPostId?.takeIf { it.isNotBlank() }?.let { put("linkedPostId", it) }
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("workspaces").document(workspace.id)
                .collection("tasks").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(
        workspaceId: String,
        taskId: String,
        status: String,
        checklistDone: Long? = null
    ): Result<Unit> {
        val path = "workspaces/$workspaceId/tasks/$taskId"
        return try {
            requireUserId()
            val updates = buildMap<String, Any> {
                put("status", status)
                checklistDone?.let { put("checklistDone", it.coerceAtLeast(0L)) }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("workspaces").document(workspaceId)
                .collection("tasks").document(taskId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CAMPAIGNS ---
    suspend fun createCampaign(
        workspace: Workspace,
        brandId: String,
        name: String,
        objective: String,
        targetAudience: String?,
        budgetIdr: Long,
        platforms: List<String>
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/campaigns"
        return try {
            val uid = requireUserId()
            require(name.isNotBlank() && objective.isNotBlank()) { "Campaign name and objective are required." }
            val payload = buildMap<String, Any> {
                put("workspaceId", workspace.id)
                put("ownerId", uid)
                put("memberUids", workspace.memberUids.ifEmpty { listOf(uid) })
                put("brandId", brandId.ifBlank { "default" })
                put("name", name.trim().take(120))
                put("objective", objective.trim().take(400))
                targetAudience?.takeIf { it.isNotBlank() }?.let { put("targetAudience", it.trim().take(300)) }
                put("budgetIdr", budgetIdr.coerceAtLeast(0L))
                put("platforms", platforms.take(11))
                put("status", "ACTIVE")
                put("reach", 0L)
                put("impressions", 0L)
                put("engagements", 0L)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("workspaces").document(workspace.id)
                .collection("campaigns").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- READ-ONLY INBOX & SOCIAL LISTENING ---
    suspend fun addListeningOrInboxNote(
        workspace: Workspace,
        platform: String,
        sourceType: String,
        authorHandle: String,
        content: String,
        sentiment: String,
        confidence: Double,
        keyword: String?
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/inbox_items"
        return try {
            val uid = requireUserId()
            val payload = buildMap<String, Any> {
                put("workspaceId", workspace.id)
                put("ownerId", uid)
                put("memberUids", workspace.memberUids.ifEmpty { listOf(uid) })
                put("platform", platform)
                put("sourceType", sourceType)
                put("authorHandle", authorHandle.trim().take(100))
                put("content", content.trim().take(2000))
                put("sentiment", sentiment)
                put("confidence", confidence.coerceIn(0.0, 1.0))
                put("unread", true)
                keyword?.takeIf { it.isNotBlank() }?.let { put("keyword", it.trim().take(100)) }
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("workspaces").document(workspace.id)
                .collection("inbox_items").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markInboxItemRead(workspaceId: String, itemId: String, unread: Boolean): Result<Unit> {
        val path = "workspaces/$workspaceId/inbox_items/$itemId"
        return try {
            requireUserId()
            db.collection("workspaces").document(workspaceId)
                .collection("inbox_items").document(itemId)
                .update(
                    mapOf(
                        "unread" to unread,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- AUTOMATIONS ---
    suspend fun createAutomation(
        workspace: Workspace,
        name: String,
        triggerType: String,
        conditionSummary: String,
        actionType: String
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/automations"
        return try {
            val uid = requireUserId()
            require(name.isNotBlank()) { "Automation name is required." }
            val payload = mapOf(
                "workspaceId" to workspace.id,
                "ownerId" to uid,
                "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                "name" to name.trim().take(100),
                "triggerType" to triggerType.trim().take(80),
                "conditionSummary" to conditionSummary.trim().take(240),
                "actionType" to actionType.trim().take(80),
                "enabled" to true,
                "executionCount" to 0L,
                "lastStatus" to "READY",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("workspaces").document(workspace.id)
                .collection("automations").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAutomation(workspaceId: String, automationId: String, enabled: Boolean): Result<Unit> {
        val path = "workspaces/$workspaceId/automations/$automationId"
        return try {
            requireUserId()
            db.collection("workspaces").document(workspaceId)
                .collection("automations").document(automationId)
                .update(
                    mapOf(
                        "enabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- AI USAGE LOGGING & QUOTA ACCOUNTING ---
    suspend fun recordAiUsage(
        workspace: Workspace,
        provider: String,
        model: String,
        requestType: String,
        promptSummary: String,
        estimatedTokens: Long,
        estimatedCostIdr: Long,
        outcome: String,
        consumeFreeQuota: Boolean,
        chargePayg: Boolean
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/ai_logs"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "workspaceId" to workspace.id,
                "userId" to uid,
                "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                "provider" to provider.take(60),
                "model" to model.take(80),
                "requestType" to requestType.take(60),
                "promptSummary" to promptSummary.trim().take(400).ifEmpty { "AI request" },
                "estimatedTokens" to estimatedTokens.coerceAtLeast(0L),
                "estimatedCostIdr" to estimatedCostIdr.coerceAtLeast(0L),
                "outcome" to outcome,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val wsRef = db.collection("workspaces").document(workspace.id)
            wsRef.collection("ai_logs").document().set(payload).await()

            val wsUpdates = buildMap<String, Any> {
                if (consumeFreeQuota) {
                    put("aiQuotaUsed", FieldValue.increment(1L))
                }
                if (chargePayg && estimatedCostIdr > 0L) {
                    put("paygSpentIdr", FieldValue.increment(estimatedCostIdr))
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            if (wsUpdates.size > 1) {
                wsRef.update(wsUpdates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- REPORTS & NOTIFICATIONS ---
    suspend fun saveReportRecord(
        workspace: Workspace,
        title: String,
        scope: String,
        dateRange: String,
        format: String,
        summary: String
    ): Result<Unit> {
        val path = "workspaces/${workspace.id}/reports"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "workspaceId" to workspace.id,
                "ownerId" to uid,
                "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
                "title" to title.trim().take(120),
                "scope" to scope.trim().take(80),
                "dateRange" to dateRange.trim().take(60),
                "format" to format,
                "summary" to summary.trim().take(2000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("workspaces").document(workspace.id)
                .collection("reports").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(workspaceId: String, notifId: String): Result<Unit> {
        val path = "workspaces/$workspaceId/notifications/$notifId"
        return try {
            requireUserId()
            db.collection("workspaces").document(workspaceId)
                .collection("notifications").document(notifId)
                .update(
                    mapOf(
                        "unread" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun createNotificationInternal(
        workspace: Workspace,
        title: String,
        body: String,
        category: String,
        deepLinkTab: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val payload = mapOf(
            "workspaceId" to workspace.id,
            "userId" to uid,
            "memberUids" to workspace.memberUids.ifEmpty { listOf(uid) },
            "title" to title.take(120),
            "body" to body.take(500),
            "category" to category.take(50),
            "unread" to true,
            "deepLinkTab" to deepLinkTab.take(50),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("workspaces").document(workspace.id)
            .collection("notifications").document().set(payload).await()
    }
}
