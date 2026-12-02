package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.PublifyStatusPill
import com.example.ui.l10n.PublifyStrings
import com.example.ui.viewmodel.PublifyWorkspaceData

@Composable
fun MoreHubScreen(
    data: PublifyWorkspaceData,
    strings: PublifyStrings,
    onOpenSubScreen: (String) -> Unit
) {
    val ws = data.activeWorkspace
    val unreadInbox = data.inboxItems.count { it.unread }
    val unreadNotifs = data.notifications.count { it.unread }
    val isSuperAdmin = data.userProfile?.email == "muhammadovella040601@gmail.com" ||
        data.userProfile?.accountRole == "SUPER_ADMIN"

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Workspace Modules", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                ws?.name ?: "Publify",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
        }

        item {
            MoreMenuItem(
                icon = Icons.Default.AutoAwesome,
                title = strings.aiAssistantTitle,
                subtitle = "Gemini 3.8 Flash • ${ws?.aiQuotaUsed ?: 0}/${ws?.aiQuotaLimit ?: 20} requests used",
                badge = if (ws?.paygEnabled == true) "PAYG" else null,
                testTag = "menu_ai_assistant",
                onClick = { onOpenSubScreen("AI_ASSISTANT") }
            )
        }

        item {
            MoreMenuItem(
                icon = Icons.Default.Inbox,
                title = strings.inboxTitle,
                subtitle = "Read-only comments, DMs, mentions & AI sentiment",
                badge = if (unreadInbox > 0) "$unreadInbox unread" else null,
                testTag = "menu_inbox",
                onClick = { onOpenSubScreen("INBOX") }
            )
        }

        item {
            MoreMenuItem(
                icon = Icons.Default.Share,
                title = "${strings.socialChannelsTitle} & ${strings.teamTitle}",
                subtitle = "11 platforms, OAuth audit, Brands & Pro 7-member RBAC",
                badge = "${data.socialAccounts.size} channels",
                testTag = "menu_channels_team",
                onClick = { onOpenSubScreen("CHANNELS_TEAM") }
            )
        }

        item {
            MoreMenuItem(
                icon = Icons.Default.Bolt,
                title = strings.automationsTitle,
                subtitle = "Triggers, conditions, actions & execution logs",
                badge = "${data.automations.count { it.enabled }} active",
                testTag = "menu_automations",
                onClick = { onOpenSubScreen("AUTOMATIONS") }
            )
        }

        item {
            MoreMenuItem(
                icon = Icons.Default.CreditCard,
                title = strings.billingTitle,
                subtitle = "Free, Pro (7-day trial), Business, Midtrans & PAYG caps",
                badge = ws?.planTier,
                testTag = "menu_billing",
                onClick = { onOpenSubScreen("BILLING") }
            )
        }

        item {
            MoreMenuItem(
                icon = Icons.Default.Notifications,
                title = strings.notificationsTitle,
                subtitle = "Approvals, publishing status & spending alerts",
                badge = if (unreadNotifs > 0) "$unreadNotifs new" else null,
                testTag = "menu_notifications",
                onClick = { onOpenSubScreen("NOTIFICATIONS") }
            )
        }

        item {
            MoreMenuItem(
                icon = Icons.Default.Palette,
                title = strings.settingsTitle,
                subtitle = "10 Themes, Light/Dark/System, 9 Languages & Sign Out",
                badge = null,
                testTag = "menu_settings",
                onClick = { onOpenSubScreen("SETTINGS") }
            )
        }

        if (isSuperAdmin) {
            item {
                MoreMenuItem(
                    icon = Icons.Default.AdminPanelSettings,
                    title = strings.superAdminTitle,
                    subtitle = "Tenant telemetry, plan overrides & audit controls",
                    badge = "ADMIN",
                    testTag = "menu_super_admin",
                    onClick = { onOpenSubScreen("SUPER_ADMIN") }
                )
            }
        }
    }
}

@Composable
private fun MoreMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String?,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (badge != null) {
                Spacer(Modifier.width(8.dp))
                PublifyStatusPill(label = badge, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}
