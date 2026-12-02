package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ai.StructuredCaptionSuggestion
import com.example.data.model.ContentPost
import com.example.data.model.ContentType
import com.example.data.model.MediaSource
import com.example.data.model.PostStatus
import com.example.data.model.SocialPlatformRegistry
import com.example.data.model.Workspace
import com.example.ui.components.PublifyEmptyState
import com.example.ui.components.PublifyStatusPill
import com.example.ui.l10n.PublifyStrings
import com.example.ui.theme.PublifyThemes
import com.example.ui.viewmodel.PublifyWorkspaceData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PublishScreen(
    data: PublifyWorkspaceData,
    strings: PublifyStrings,
    languageCode: String,
    aiCaptionSuggestion: StructuredCaptionSuggestion?,
    isAiLoading: Boolean,
    onRequestAiCaption: (topic: String, platforms: List<String>, tone: String, languageCode: String) -> Unit,
    onConsumeSuggestion: () -> Unit,
    onSavePost: (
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
    ) -> Unit,
    onUpdatePostStatus: (Workspace, String, PostStatus, String?) -> Unit,
    onRetryPost: (String, ContentPost) -> Unit
) {
    val ws = data.activeWorkspace ?: return
    var subTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Composer") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Calendar & Queue") })
            Tab(
                selected = subTab == 2,
                onClick = { subTab = 2 },
                text = {
                    val count = data.posts.count { it.status == PostStatus.AWAITING_APPROVAL.name }
                    Text(if (count > 0) "Approvals ($count)" else "Approvals")
                }
            )
        }

        when (subTab) {
            0 -> ComposerTab(
                workspace = ws,
                data = data,
                languageCode = languageCode,
                aiSuggestion = aiCaptionSuggestion,
                isAiLoading = isAiLoading,
                onRequestAiCaption = onRequestAiCaption,
                onConsumeSuggestion = onConsumeSuggestion,
                onSavePost = { brandId, title, caption, hashtags, mediaSrc, mediaSum, dests, type, status, schedMs, campId, loc ->
                    onSavePost(ws, brandId, title, caption, hashtags, mediaSrc, mediaSum, dests, type, status, schedMs, campId, loc)
                    subTab = 1
                }
            )
            1 -> CalendarQueueTab(
                workspace = ws,
                posts = data.posts,
                onUpdatePostStatus = onUpdatePostStatus,
                onRetryPost = onRetryPost
            )
            2 -> ApprovalsTab(
                workspace = ws,
                posts = data.posts,
                onUpdatePostStatus = onUpdatePostStatus
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComposerTab(
    workspace: Workspace,
    data: PublifyWorkspaceData,
    languageCode: String,
    aiSuggestion: StructuredCaptionSuggestion?,
    isAiLoading: Boolean,
    onRequestAiCaption: (String, List<String>, String, String) -> Unit,
    onConsumeSuggestion: () -> Unit,
    onSavePost: (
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
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var hashtags by remember { mutableStateOf("") }
    var locationTag by remember { mutableStateOf("") }
    var selectedBrandId by remember(data.brands) { mutableStateOf(data.brands.firstOrNull()?.id ?: "default") }
    var selectedType by remember { mutableStateOf(ContentType.POST) }
    val selectedPlatforms = remember { mutableStateListOf("Instagram", "LinkedIn") }
    var scheduleHoursAhead by remember { mutableIntStateOf(24) }

    var pickedGalleryUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var driveDocumentName by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker (Google Play Policy Compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            pickedGalleryUris = uris
            driveDocumentName = null
        }
    }

    // SAF Document Picker for Google Drive / Cloud Docs (no storage permissions needed)
    val drivePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            driveDocumentName = uri.lastPathSegment ?: "Google Drive asset"
            pickedGalleryUris = emptyList()
        }
    }

    LaunchedEffect(aiSuggestion) {
        if (aiSuggestion != null) {
            caption = aiSuggestion.caption
            hashtags = aiSuggestion.hashtags
            onConsumeSuggestion()
        }
    }

    val mediaSource = when {
        pickedGalleryUris.isNotEmpty() -> MediaSource.GALLERY
        driveDocumentName != null -> MediaSource.GOOGLE_DRIVE
        else -> MediaSource.NONE
    }
    val mediaSummary = when (mediaSource) {
        MediaSource.GALLERY -> "${pickedGalleryUris.size} gallery item(s) attached (transient)"
        MediaSource.GOOGLE_DRIVE -> "Google Drive: $driveDocumentName"
        MediaSource.NONE -> null
    }
    val anySupportsLocation = selectedPlatforms.any { SocialPlatformRegistry.find(it).supportsLocationTag }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Cross-Platform Composer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Import transient media from Gallery or Google Drive (no permanent Media Library).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Brand Selector
        if (data.brands.isNotEmpty()) {
            item {
                Text("Brand", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.brands.forEach { brand ->
                        FilterChip(
                            selected = selectedBrandId == brand.id,
                            onClick = { selectedBrandId = brand.id },
                            label = { Text(brand.name) }
                        )
                    }
                }
            }
        }

        // 11-Platform Destination Picker with Capability Mapping
        item {
            Text("Destinations (Capability-Aware)", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SocialPlatformRegistry.allPlatforms.forEach { spec ->
                    val selected = selectedPlatforms.contains(spec.name)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (selected && selectedPlatforms.size > 1) selectedPlatforms.remove(spec.name)
                            else if (!selected) selectedPlatforms.add(spec.name)
                        },
                        label = { Text("${spec.name} • ${spec.defaultMode.label}") }
                    )
                }
            }
        }

        // Content Type
        item {
            Text("Format", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ContentType.entries.forEach { ct ->
                    FilterChip(
                        selected = selectedType == ct,
                        onClick = { selectedType = ct },
                        label = { Text(ct.label) }
                    )
                }
            }
        }

        // Title, Caption, AI Generator, Hashtags
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Post Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("composer_title_input")
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Caption") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("composer_caption_input")
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        val topic = title.ifBlank { caption.ifBlank { "Product launch update for ${workspace.name}" } }
                        onRequestAiCaption(topic, selectedPlatforms.toList(), "Professional & Engaging", languageCode)
                    },
                    enabled = !isAiLoading,
                    modifier = Modifier.testTag("composer_ai_caption_button")
                ) {
                    if (isAiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("AI Caption & Hashtags")
                }
                Text(
                    "${caption.length}/5000",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = hashtags,
                onValueChange = { hashtags = it },
                label = { Text("Hashtags") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (anySupportsLocation) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = locationTag,
                    onValueChange = { locationTag = it },
                    label = { Text("Location Tag (Instagram / Facebook / YouTube)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Transient Media Import (Device Photo Picker + Google Drive SAF)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Media Attachment (Transient Import)", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            modifier = Modifier.weight(1f).testTag("pick_gallery_button")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gallery")
                        }
                        OutlinedButton(
                            onClick = { drivePickerLauncher.launch(arrayOf("image/*", "video/*", "application/pdf")) },
                            modifier = Modifier.weight(1f).testTag("pick_drive_button")
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Google Drive")
                        }
                    }

                    if (pickedGalleryUris.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pickedGalleryUris.take(3).forEach { uri ->
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Selected media preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                    } else if (driveDocumentName != null) {
                        Text(
                            "Attached from Google Drive: $driveDocumentName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Schedule Window + Actions
        item {
            Text("Schedule Window", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Now / Draft", 2 to "In 2h", 24 to "Tomorrow", 72 to "In 3 days").forEach { (hrs, lbl) ->
                    FilterChip(
                        selected = scheduleHoursAhead == hrs,
                        onClick = { scheduleHoursAhead = hrs },
                        label = { Text(lbl) }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            val scheduledMs = if (scheduleHoursAhead == 0) 0L else System.currentTimeMillis() + scheduleHoursAhead * 3_600_000L

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSavePost(
                                selectedBrandId, title, caption, hashtags, mediaSource.name, mediaSummary,
                                selectedPlatforms.toList(), selectedType.name, PostStatus.DRAFT, scheduledMs, null, locationTag
                            )
                            title = ""; caption = ""; hashtags = ""
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("save_draft_button")
                ) {
                    Text("Save Draft")
                }
                OutlinedButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSavePost(
                                selectedBrandId, title, caption, hashtags, mediaSource.name, mediaSummary,
                                selectedPlatforms.toList(), selectedType.name, PostStatus.AWAITING_APPROVAL, scheduledMs, null, locationTag
                            )
                            title = ""; caption = ""; hashtags = ""
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("request_approval_button")
                ) {
                    Text("For Approval")
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val targetMs = if (scheduledMs == 0L) System.currentTimeMillis() + 300_000L else scheduledMs
                        onSavePost(
                            selectedBrandId, title, caption, hashtags, mediaSource.name, mediaSummary,
                            selectedPlatforms.toList(), selectedType.name, PostStatus.SCHEDULED, targetMs, null, locationTag
                        )
                        title = ""; caption = ""; hashtags = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("schedule_post_button")
            ) {
                Icon(Icons.Default.ScheduleSend, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Schedule Post")
            }
        }
    }
}

@Composable
private fun CalendarQueueTab(
    workspace: Workspace,
    posts: List<ContentPost>,
    onUpdatePostStatus: (Workspace, String, PostStatus, String?) -> Unit,
    onRetryPost: (String, ContentPost) -> Unit
) {
    var filterStatus by remember { mutableStateOf("ALL") }
    val filtered = remember(posts, filterStatus) {
        val base = if (filterStatus == "ALL") posts else posts.filter { it.status == filterStatus }
        base.sortedByDescending { it.scheduledEpochMs }
    }
    val fmt = SimpleDateFormat("EEE, dd MMM yyyy • HH:mm", Locale.getDefault())

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "SCHEDULED", "DRAFT", "PUBLISHED", "FAILED").forEach { status ->
                    FilterChip(
                        selected = filterStatus == status,
                        onClick = { filterStatus = status },
                        label = { Text(status) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                PublifyEmptyState(
                    icon = Icons.Default.CalendarMonth,
                    title = "Calendar Queue Clear",
                    subtitle = "Create a post in the Composer tab to populate your publishing calendar."
                )
            }
        } else {
            items(filtered, key = { it.id }) { post ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(post.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            PublifyStatusPill(
                                label = post.status.replace('_', ' '),
                                color = when (post.status) {
                                    PostStatus.PUBLISHED.name, PostStatus.APPROVED.name -> PublifyThemes.SuccessGreen
                                    PostStatus.FAILED.name -> PublifyThemes.DangerRed
                                    PostStatus.AWAITING_APPROVAL.name -> PublifyThemes.WarningAmber
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                        Text(
                            "${post.contentType} • ${post.destinations.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (post.caption.isNotBlank()) {
                            Text(post.caption, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        }
                        Text(
                            text = if (post.scheduledEpochMs > 0L) fmt.format(Date(post.scheduledEpochMs)) else "Draft / Unscheduled",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (post.status == PostStatus.FAILED.name) {
                                OutlinedButton(onClick = { onRetryPost(workspace.id, post) }) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Retry (${post.retryCount})")
                                }
                            }
                            if (post.status == PostStatus.DRAFT.name || post.status == PostStatus.APPROVED.name) {
                                TextButton(onClick = {
                                    onUpdatePostStatus(workspace, post.id, PostStatus.SCHEDULED, null)
                                }) {
                                    Text("Move to Queue")
                                }
                            }
                            if (post.status != PostStatus.ARCHIVED.name) {
                                TextButton(onClick = {
                                    onUpdatePostStatus(workspace, post.id, PostStatus.ARCHIVED, "Archived by user")
                                }) {
                                    Text("Archive")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApprovalsTab(
    workspace: Workspace,
    posts: List<ContentPost>,
    onUpdatePostStatus: (Workspace, String, PostStatus, String?) -> Unit
) {
    val pending = posts.filter {
        it.status == PostStatus.AWAITING_APPROVAL.name || it.status == PostStatus.CHANGES_REQUESTED.name
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (pending.isEmpty()) {
            item {
                PublifyEmptyState(
                    icon = Icons.Default.Check,
                    title = "No Pending Approvals",
                    subtitle = "Send a draft for approval from the Composer to test your team & client review flow."
                )
            }
        } else {
            items(pending, key = { it.id }) { post ->
                var note by remember(post.id) { mutableStateOf("") }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(post.title, style = MaterialTheme.typography.titleMedium)
                            PublifyStatusPill(label = post.status.replace('_', ' '), color = PublifyThemes.WarningAmber)
                        }
                        Text(post.caption, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Destinations: ${post.destinations.joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Reviewer comment / revision note") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onUpdatePostStatus(
                                        workspace,
                                        post.id,
                                        PostStatus.APPROVED,
                                        note.ifBlank { "Approved for publishing" }
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve")
                            }
                            OutlinedButton(
                                onClick = {
                                    onUpdatePostStatus(
                                        workspace,
                                        post.id,
                                        PostStatus.CHANGES_REQUESTED,
                                        note.ifBlank { "Please revise caption & creative" }
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Request Revision")
                            }
                        }
                    }
                }
            }
        }
    }
}
