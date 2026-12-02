package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlanTier
import com.example.data.model.PostStatus
import com.example.data.model.TaskStatus
import com.example.data.preferences.LocalUiPreferences
import com.example.ui.components.FreeTierAdNoticeCard
import com.example.ui.components.PublifyEmptyState
import com.example.ui.components.PublifyMetricCard
import com.example.ui.components.PublifySectionHeader
import com.example.ui.components.PublifyStatusPill
import com.example.ui.components.WorkspaceSelectorPill
import com.example.ui.l10n.PublifyStrings
import com.example.ui.theme.PublifyThemes
import com.example.ui.viewmodel.PublifyWorkspaceData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    data: PublifyWorkspaceData,
    prefs: LocalUiPreferences,
    strings: PublifyStrings,
    onOpenWorkspaceSwitcher: () -> Unit,
    onNavigateTab: (String) -> Unit,
    onOpenSubScreen: (String) -> Unit
) {
    val ws = data.activeWorkspace
    val unreadNotifs = data.notifications.count { it.unread }
    val awaitingApproval = data.posts.count { it.status == PostStatus.AWAITING_APPROVAL.name }
    val scheduledCount = data.posts.count { it.status == PostStatus.SCHEDULED.name }
    val openTasks = data.tasks.count { it.status != TaskStatus.DONE.name }
    val planTier = PlanTier.entries.firstOrNull { it.name == ws?.planTier } ?: PlanTier.FREE

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Top Header with Workspace Switcher & Notification Bell
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.welcomeBack}, ${data.userProfile?.displayName?.ifBlank { "Creator" } ?: "Creator"}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    WorkspaceSelectorPill(
                        workspace = ws,
                        onClick = onOpenWorkspaceSwitcher
                    )
                }

                IconButton(
                    onClick = { onOpenSubScreen("NOTIFICATIONS") },
                    modifier = Modifier.testTag("notifications_bell_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifs > 0) {
                                Badge { Text(unreadNotifs.toString()) }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = strings.notificationsTitle
                        )
                    }
                }
            }
        }

        // Branded Ocean Blue Hero Summary Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.height(148.dp).fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner_1796229432009),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xE00A2540), Color(0x99168BDB))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PublifyStatusPill(
                                label = "${planTier.displayName.uppercase()} PLAN",
                                color = Color(0xFF7DD3FC)
                            )
                            Text(
                                text = "${data.brands.size} Brands • ${data.members.size}/${ws?.maxMembers ?: 1} Seats",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        Column {
                            Text(
                                text = ws?.name ?: "Publify Workspace",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$scheduledCount scheduled • $awaitingApproval awaiting approval • $openTasks open tasks",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // Ad-supported Free Tier Notice (hidden for paid plans per PRD)
        if (!planTier.adFree) {
            item {
                FreeTierAdNoticeCard(onUpgradeClick = { onOpenSubScreen("BILLING") })
            }
        }

        // Quick Action Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    AssistChip(
                        onClick = { onNavigateTab("PUBLISH") },
                        label = { Text(strings.createPost) },
                        leadingIcon = { Icon(Icons.Default.AddCircleOutline, contentDescription = null) },
                        modifier = Modifier.testTag("quick_new_post_chip")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onOpenSubScreen("AI_ASSISTANT") },
                        label = { Text(strings.aiAssistantTitle) },
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                        modifier = Modifier.testTag("quick_ai_chip")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onOpenSubScreen("CHANNELS_TEAM") },
                        label = { Text("Channels (${data.socialAccounts.size})") },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                        modifier = Modifier.testTag("quick_channels_chip")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onNavigateTab("PROJECTS") },
                        label = { Text("New Task") },
                        leadingIcon = { Icon(Icons.Default.FolderOpen, contentDescription = null) }
                    )
                }
            }
        }

        // Customizable KPI Widgets
        if (prefs.showPipelineWidget) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PublifyMetricCard(
                        title = "Publishing Queue",
                        value = "$scheduledCount",
                        subtitle = "$awaitingApproval pending approval",
                        icon = Icons.Default.ScheduleSend,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    PublifyMetricCard(
                        title = "Active Campaigns",
                        value = "${data.campaigns.count { it.status == "ACTIVE" }}",
                        subtitle = "${data.socialAccounts.size}/${ws?.socialAccountLimit ?: 3} channels",
                        icon = Icons.Default.Campaign,
                        accent = PublifyThemes.SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (prefs.showAiQuotaWidget && ws != null) {
            item {
                val progress = if (ws.aiQuotaLimit > 0L) {
                    (ws.aiQuotaUsed.toFloat() / ws.aiQuotaLimit.toFloat()).coerceIn(0f, 1f)
                } else 0f
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("AI Assistant Quota & PAYG", style = MaterialTheme.typography.titleSmall)
                            PublifyStatusPill(
                                label = if (ws.paygEnabled) "PAYG ON" else "FREE QUOTA",
                                color = if (ws.paygEnabled) PublifyThemes.WarningAmber else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${ws.aiQuotaUsed} / ${ws.aiQuotaLimit} requests used • PAYG Spent: Rp ${ws.paygSpentIdr} / Rp ${ws.paygCapIdr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (prefs.showRevenueWidget) {
            item {
                PublifySectionHeader(
                    title = "Content Pipeline & Approvals",
                    actionLabel = "View all",
                    onAction = { onNavigateTab("PUBLISH") }
                )
            }
        }

        if (data.posts.isEmpty()) {
            item {
                PublifyEmptyState(
                    icon = Icons.Default.ScheduleSend,
                    title = "Ready to publish across 11 channels",
                    subtitle = strings.emptyPostsTip,
                    ctaLabel = strings.createPost,
                    onCtaClick = { onNavigateTab("PUBLISH") }
                )
            }
        } else {
            items(data.posts.take(5), key = { it.id }) { post ->
                val dateFmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                val statusColor = when (post.status) {
                    PostStatus.PUBLISHED.name, PostStatus.APPROVED.name -> PublifyThemes.SuccessGreen
                    PostStatus.AWAITING_APPROVAL.name -> PublifyThemes.WarningAmber
                    PostStatus.FAILED.name, PostStatus.CHANGES_REQUESTED.name -> PublifyThemes.DangerRed
                    else -> MaterialTheme.colorScheme.primary
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(post.title, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${post.destinations.joinToString(", ")} • ${if (post.scheduledEpochMs > 0L) dateFmt.format(Date(post.scheduledEpochMs)) else "Unscheduled"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        PublifyStatusPill(label = post.status.replace('_', ' '), color = statusColor)
                    }
                }
            }
        }

        // Open Tasks preview
        item {
            PublifySectionHeader(
                title = "Team Tasks",
                actionLabel = "Board",
                onAction = { onNavigateTab("PROJECTS") }
            )
        }

        if (data.tasks.isEmpty()) {
            item {
                PublifyEmptyState(
                    icon = Icons.Default.CheckCircle,
                    title = "No open tasks",
                    subtitle = strings.emptyTasksTip,
                    ctaLabel = "Open Projects",
                    onCtaClick = { onNavigateTab("PROJECTS") }
                )
            }
        } else {
            items(data.tasks.take(4), key = { it.id }) { task ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${task.assigneeName} • ${task.priority}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        PublifyStatusPill(
                            label = task.status.replace('_', ' '),
                            color = if (task.status == TaskStatus.DONE.name) PublifyThemes.SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
