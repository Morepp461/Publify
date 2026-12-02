package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: default

enum class PlanTier(
    val displayName: String,
    val priceIdrMonthly: Long,
    val priceUsdMonthly: Int,
    val maxMembers: Int,
    val socialAccountLimit: Int,
    val scheduledPostQuota: Int,
    val aiQuotaLimit: Int,
    val adFree: Boolean,
    val supportsPayg: Boolean
) {
    FREE("Free", 0L, 0, 1, 3, 30, 20, false, false),
    PRO("Pro", 99_000L, 7, 7, 10, 250, 150, true, false),
    BUSINESS("Business", 399_000L, 25, 25, 30, 1000, 500, true, true),
    ENTERPRISE("Enterprise", 1_499_000L, 99, 100, 100, 10000, 2500, true, true)
}

enum class WorkspaceRole(
    val label: String,
    val canApprove: Boolean,
    val canPublish: Boolean,
    val canManageMembers: Boolean,
    val canManageBilling: Boolean
) {
    OWNER("Owner", true, true, true, true),
    ADMIN("Admin", true, true, true, true),
    MANAGER("Manager", true, true, false, false),
    EDITOR("Editor", false, false, false, false),
    PUBLISHER("Publisher", false, true, false, false),
    ANALYST("Analyst", false, false, false, false),
    CLIENT("Client / Viewer", true, false, false, false)
}

enum class PostStatus(val label: String) {
    DRAFT("Draft"),
    AWAITING_APPROVAL("Awaiting Approval"),
    CHANGES_REQUESTED("Changes Requested"),
    APPROVED("Approved"),
    SCHEDULED("Scheduled"),
    PUBLISHING("Publishing"),
    PUBLISHED("Published"),
    FAILED("Failed"),
    ARCHIVED("Archived")
}

enum class ContentType(val label: String) {
    POST("Post"),
    REEL("Reel"),
    SHORT("Short"),
    STORY("Story"),
    CAROUSEL("Carousel"),
    TEXT("Text")
}

enum class MediaSource(val label: String) {
    NONE("No Media"),
    GALLERY("Device Gallery"),
    GOOGLE_DRIVE("Google Drive")
}

enum class TaskStatus(val label: String) {
    TODO("To Do"),
    IN_PROGRESS("Working on it"),
    REVIEW("Review"),
    DONE("Done")
}

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    URGENT("Urgent")
}

enum class SocialConnectionMode(val label: String) {
    DIRECT_API("Direct API"),
    ASSISTED("Assisted Native"),
    READ_ONLY("Read-Only")
}

enum class SocialAccountStatus(val label: String) {
    CONNECTED("Connected"),
    EXPIRING("Token Expiring"),
    REVOKED("Revoked"),
    PENDING_APPROVAL("App Review Needed")
}

data class SocialPlatformSpec(
    val name: String,
    val defaultMode: SocialConnectionMode,
    val supportedFormats: List<ContentType>,
    val supportsLocationTag: Boolean,
    val supportsMusicAttachment: Boolean,
    val supportsInboxReadOnly: Boolean,
    val requiredScopes: String,
    val apiLimitationNote: String
)

object SocialPlatformRegistry {
    val allPlatforms: List<SocialPlatformSpec> = listOf(
        SocialPlatformSpec(
            name = "Instagram",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.POST, ContentType.REEL, ContentType.CAROUSEL, ContentType.STORY),
            supportsLocationTag = true,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = true,
            requiredScopes = "instagram_basic,instagram_content_publish,instagram_manage_insights,instagram_manage_comments",
            apiLimitationNote = "Requires Professional/Business account linked to a Meta Page; music attachment restricted in Content Publishing API."
        ),
        SocialPlatformSpec(
            name = "Facebook",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.POST, ContentType.REEL, ContentType.CAROUSEL, ContentType.TEXT),
            supportsLocationTag = true,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = true,
            requiredScopes = "pages_manage_posts,pages_read_engagement,read_insights",
            apiLimitationNote = "Page publishing requires Meta App Review for pages_manage_posts."
        ),
        SocialPlatformSpec(
            name = "TikTok",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.REEL, ContentType.POST),
            supportsLocationTag = false,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = false,
            requiredScopes = "user.info.basic,video.publish,video.list",
            apiLimitationNote = "Direct Post API requires TikTok Content Posting audit approval; unaudited apps default to private/inbox upload."
        ),
        SocialPlatformSpec(
            name = "YouTube",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.SHORT, ContentType.POST),
            supportsLocationTag = true,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = true,
            requiredScopes = "youtube.upload,youtube.readonly,yt-analytics.readonly",
            apiLimitationNote = "YouTube Data API v3 enforces daily upload unit quotas; unverified projects upload videos as private."
        ),
        SocialPlatformSpec(
            name = "X",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.TEXT, ContentType.POST),
            supportsLocationTag = false,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = true,
            requiredScopes = "tweet.read,tweet.write,users.read,offline.access",
            apiLimitationNote = "X API v2 write volume and analytics metrics depend on Basic/Pro developer tier."
        ),
        SocialPlatformSpec(
            name = "Threads",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.TEXT, ContentType.POST, ContentType.CAROUSEL),
            supportsLocationTag = false,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = true,
            requiredScopes = "threads_basic,threads_content_publish,threads_manage_insights",
            apiLimitationNote = "Requires Meta Threads API permissions and creator opt-in."
        ),
        SocialPlatformSpec(
            name = "LinkedIn",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.TEXT, ContentType.POST, ContentType.CAROUSEL),
            supportsLocationTag = false,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = false,
            requiredScopes = "w_member_social,r_organization_social,w_organization_social",
            apiLimitationNote = "Organization Page posting requires LinkedIn Community Management API approval."
        ),
        SocialPlatformSpec(
            name = "Pinterest",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.POST),
            supportsLocationTag = false,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = false,
            requiredScopes = "boards:read,pins:read,pins:write,user_accounts:read",
            apiLimitationNote = "Pinterest v5 production pin creation requires Standard Access review."
        ),
        SocialPlatformSpec(
            name = "Telegram",
            defaultMode = SocialConnectionMode.DIRECT_API,
            supportedFormats = listOf(ContentType.TEXT, ContentType.POST),
            supportsLocationTag = false,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = false,
            requiredScopes = "Bot API Admin (Channel Post)",
            apiLimitationNote = "Publishes via Bot API to channels where the Publify bot is added as administrator; reach analytics limited."
        ),
        SocialPlatformSpec(
            name = "WhatsApp Business",
            defaultMode = SocialConnectionMode.READ_ONLY,
            supportedFormats = listOf(ContentType.TEXT, ContentType.POST),
            supportsLocationTag = false,
            supportsMusicAttachment = false,
            supportsInboxReadOnly = true,
            requiredScopes = "whatsapp_business_management,whatsapp_business_messaging",
            apiLimitationNote = "Cloud API requires approved message templates for outbound broadcasts; Unified Inbox remains read-only."
        ),
        SocialPlatformSpec(
            name = "Snapchat",
            defaultMode = SocialConnectionMode.ASSISTED,
            supportedFormats = listOf(ContentType.STORY, ContentType.REEL),
            supportsLocationTag = false,
            supportsMusicAttachment = true,
            supportsInboxReadOnly = false,
            requiredScopes = "Creative Kit / Public Profile API",
            apiLimitationNote = "Public publishing relies on Creative Kit assisted share or approved Snap Business Public Profile API."
        )
    )

    fun find(name: String): SocialPlatformSpec =
        allPlatforms.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: allPlatforms.first()
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val accountRole: String = "USER",
    val languageCode: String = "en",
    val themeId: String = "ocean_blue",
    val themeMode: String = "SYSTEM",
    val activeWorkspaceId: String? = null,
    val notifyApprovals: Boolean = true,
    val notifyPublishing: Boolean = true,
    val notifyAiThreshold: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Workspace(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val agencyMode: Boolean = false,
    val planTier: String = "FREE",
    val proTrialActive: Boolean = false,
    val billingCurrency: String = "IDR",
    val maxMembers: Long = 1L,
    val socialAccountLimit: Long = 3L,
    val scheduledPostQuota: Long = 30L,
    val aiQuotaLimit: Long = 20L,
    val aiQuotaUsed: Long = 0L,
    val paygEnabled: Boolean = false,
    val paygCapIdr: Long = 0L,
    val paygSpentIdr: Long = 0L,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkspaceMember(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "EDITOR",
    val status: String = "ACTIVE",
    val invitedBy: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Brand(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val description: String? = null,
    val defaultHashtags: String? = null,
    val accentColorHex: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SocialAccount(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val brandId: String = "",
    val platform: String = "",
    val handle: String = "",
    val displayName: String = "",
    val connectionMode: String = "DIRECT_API",
    val status: String = "PENDING_APPROVAL",
    val grantedScopes: String? = null,
    val followersCount: Long = 0L,
    val engagementRate: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentPost(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val authorId: String = "",
    val memberUids: List<String> = emptyList(),
    val brandId: String = "",
    val title: String = "",
    val caption: String = "",
    val hashtags: String? = null,
    val mediaSource: String = "NONE",
    val mediaSummary: String? = null,
    val destinations: List<String> = emptyList(),
    val contentType: String = "POST",
    val status: String = "DRAFT",
    val scheduledEpochMs: Long = 0L,
    val approvalNote: String? = null,
    val approvedBy: String? = null,
    val campaignId: String? = null,
    val locationTag: String? = null,
    val retryCount: Long = 0L,
    val lastError: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Project(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val brandId: String = "",
    val name: String = "",
    val description: String? = null,
    val status: String = "ACTIVE",
    val dueEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProjectTask(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val projectId: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val description: String? = null,
    val assigneeName: String = "",
    val priority: String = "MEDIUM",
    val status: String = "TODO",
    val dueEpochMs: Long = 0L,
    val checklistDone: Long = 0L,
    val checklistTotal: Long = 0L,
    val linkedPostId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Campaign(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val brandId: String = "",
    val name: String = "",
    val objective: String = "",
    val targetAudience: String? = null,
    val budgetIdr: Long = 0L,
    val platforms: List<String> = emptyList(),
    val status: String = "PLANNING",
    val reach: Long = 0L,
    val impressions: Long = 0L,
    val engagements: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InboxItem(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val platform: String = "",
    val sourceType: String = "MENTION",
    val authorHandle: String = "",
    val content: String = "",
    val sentiment: String = "NEUTRAL",
    val confidence: Double = 0.0,
    val unread: Boolean = true,
    val keyword: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AutomationWorkflow(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val triggerType: String = "",
    val conditionSummary: String = "",
    val actionType: String = "",
    val enabled: Boolean = true,
    val executionCount: Long = 0L,
    val lastStatus: String = "READY",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiUsageLog(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val userId: String = "",
    val memberUids: List<String> = emptyList(),
    val provider: String = "",
    val model: String = "",
    val requestType: String = "",
    val promptSummary: String = "",
    val estimatedTokens: Long = 0L,
    val estimatedCostIdr: Long = 0L,
    val outcome: String = "SUCCESS",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkspaceNotification(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val userId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val body: String = "",
    val category: String = "SYSTEM",
    val unread: Boolean = true,
    val deepLinkTab: String = "DASHBOARD",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportRecord(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val scope: String = "",
    val dateRange: String = "",
    val format: String = "PDF",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
