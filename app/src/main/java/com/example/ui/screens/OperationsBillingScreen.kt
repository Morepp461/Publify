package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PlanTier
import com.example.data.model.Workspace
import com.example.data.preferences.LocalUiPreferences
import com.example.ui.components.PublifyMetricCard
import com.example.ui.components.PublifyStatusPill
import com.example.ui.l10n.PublifyL10n
import com.example.ui.theme.PublifyThemes
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.PublifyWorkspaceData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutomationsScreen(
    data: PublifyWorkspaceData,
    onCreateAutomation: (Workspace, name: String, trigger: String, condition: String, action: String) -> Unit,
    onToggleAutomation: (workspaceId: String, automationId: String, enabled: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ws = data.activeWorkspace ?: return
    var showCreate by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workflow Automations") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = { showCreate = true }) { Icon(Icons.Default.Add, contentDescription = "Add Automation") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            item {
                Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Create Trigger-Condition-Action Rule")
                }
            }
            items(data.automations, key = { it.id }) { auto ->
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
                            Text(auto.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "When ${auto.triggerType} (${auto.conditionSummary}) -> ${auto.actionType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Runs: ${auto.executionCount} • Status: ${auto.lastStatus}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Switch(
                            checked = auto.enabled,
                            onCheckedChange = { onToggleAutomation(ws.id, auto.id, it) }
                        )
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var trigger by remember { mutableStateOf("POST_APPROVED") }
        var condition by remember { mutableStateOf("Destination includes Instagram") }
        var action by remember { mutableStateOf("ADD_TO_PUBLISHING_QUEUE") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("New Automation Rule") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Rule Name") }, singleLine = true)
                    OutlinedTextField(value = trigger, onValueChange = { trigger = it }, label = { Text("Trigger") }, singleLine = true)
                    OutlinedTextField(value = condition, onValueChange = { condition = it }, label = { Text("Condition") })
                    OutlinedTextField(value = action, onValueChange = { action = it }, label = { Text("Action") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onCreateAutomation(ws, name, trigger, condition, action)
                        showCreate = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingPaygScreen(
    data: PublifyWorkspaceData,
    onUpdatePlanAndPayg: (
        Workspace,
        plan: PlanTier,
        proTrial: Boolean,
        currency: String,
        paygEnabled: Boolean,
        paygCapIdr: Long
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ws = data.activeWorkspace ?: return
    var currency by remember(ws.billingCurrency) { mutableStateOf(ws.billingCurrency) }
    var paygEnabled by remember(ws.paygEnabled) { mutableStateOf(ws.paygEnabled) }
    var paygCapText by remember(ws.paygCapIdr) { mutableStateOf(ws.paygCapIdr.takeIf { it > 0 }?.toString() ?: "150000") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subscription, Midtrans & PAYG") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Payment Gateway: Midtrans (IDR Settlement)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Local display supports IDR and USD; Midtrans settles natively in IDR at checkout. Pro includes a 7-day free trial and 7 total team seats (1 owner + 6 invited).",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("IDR", "USD").forEach { curr ->
                                FilterChip(selected = currency == curr, onClick = { currency = curr }, label = { Text(curr) })
                            }
                        }
                    }
                }
            }

            items(PlanTier.entries) { tier ->
                val isCurrent = ws.planTier == tier.name
                val priceLabel = if (currency == "IDR") "Rp ${tier.priceIdrMonthly}/mo" else "$${tier.priceUsdMonthly}/mo"
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(if (isCurrent) 2.dp else 1.dp, if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${tier.displayName} • $priceLabel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (isCurrent) PublifyStatusPill(label = "ACTIVE", color = PublifyThemes.SuccessGreen)
                        }
                        Text(
                            "${tier.maxMembers} seats • ${tier.socialAccountLimit} channels • ${tier.scheduledPostQuota} posts/mo • ${tier.aiQuotaLimit} AI reqs • ${if (tier.adFree) "Ad-Free" else "With Ads"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!isCurrent) {
                            Button(
                                onClick = {
                                    onUpdatePlanAndPayg(
                                        ws,
                                        tier,
                                        tier == PlanTier.PRO,
                                        currency,
                                        tier.supportsPayg && paygEnabled,
                                        paygCapText.toLongOrNull() ?: 150000L
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (tier == PlanTier.PRO) "Start 7-Day Pro Free Trial" else "Select ${tier.displayName}")
                            }
                        }
                    }
                }
            }

            item {
                val activeTier = PlanTier.entries.firstOrNull { it.name == ws.planTier } ?: PlanTier.FREE
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PAYG AI Spending Guardrails", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            if (activeTier.supportsPayg) {
                                "Authorize a strict monthly PAYG spending cap in IDR. Requests stop automatically at the cap."
                            } else {
                                "PAYG AI requires Business or Enterprise plan. Disabled by default."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Authorize PAYG AI")
                            Switch(
                                checked = paygEnabled && activeTier.supportsPayg,
                                enabled = activeTier.supportsPayg,
                                onCheckedChange = { paygEnabled = it }
                            )
                        }
                        if (activeTier.supportsPayg) {
                            OutlinedTextField(
                                value = paygCapText,
                                onValueChange = { paygCapText = it.filter(Char::isDigit) },
                                label = { Text("Monthly PAYG Cap (IDR)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onUpdatePlanAndPayg(
                                        ws,
                                        activeTier,
                                        ws.proTrialActive,
                                        currency,
                                        paygEnabled,
                                        paygCapText.toLongOrNull() ?: 0L
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Save PAYG Authorization") }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    data: PublifyWorkspaceData,
    onMarkRead: (workspaceId: String, notifId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ws = data.activeWorkspace ?: return
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            if (data.notifications.isEmpty()) {
                item {
                    Text(
                        "No notifications yet. Approvals, scheduled posts, and team invites appear here in real time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(data.notifications, key = { it.id }) { notif ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.unread) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall)
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (notif.unread) {
                                TextButton(onClick = { onMarkRead(ws.id, notif.id) }) { Text("Read") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    data: PublifyWorkspaceData,
    prefs: LocalUiPreferences,
    onSelectTheme: (presetId: String, mode: ThemeMode) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onUpdateWidgets: (revenue: Boolean, pipeline: Boolean, aiQuota: Boolean) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings, 10 Themes & Localization") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            item {
                Text("Color Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { onSelectTheme(prefs.themePresetId, mode) },
                            label = { Text(mode.name) }
                        )
                    }
                }
            }

            item {
                Text("10 Preset Themes (Ocean Blue Default)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PublifyThemes.presets.forEach { preset ->
                        val selected = prefs.themePresetId == preset.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) preset.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.clickable { onSelectTheme(preset.id, prefs.themeMode) }
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(preset.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(preset.label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            item {
                Text("Language (9 PRD Languages)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PublifyL10n.supportedLanguages.forEach { lang ->
                        FilterChip(
                            selected = prefs.languageCode == lang.code,
                            onClick = { onSelectLanguage(lang.code) },
                            label = { Text(lang.nativeName) }
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Dashboard Widgets", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Content Pipeline Widget")
                            Switch(checked = prefs.showRevenueWidget, onCheckedChange = { onUpdateWidgets(it, prefs.showPipelineWidget, prefs.showAiQuotaWidget) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Queue & Campaign KPIs")
                            Switch(checked = prefs.showPipelineWidget, onCheckedChange = { onUpdateWidgets(prefs.showRevenueWidget, it, prefs.showAiQuotaWidget) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("AI Quota & PAYG Meter")
                            Switch(checked = prefs.showAiQuotaWidget, onCheckedChange = { onUpdateWidgets(prefs.showRevenueWidget, prefs.showPipelineWidget, it) })
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out (${data.userProfile?.email ?: "Account"})")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminScreen(
    data: PublifyWorkspaceData,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Super Admin Operations") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    PublifyMetricCard(
                        title = "Workspaces",
                        value = "${data.workspaces.size}",
                        subtitle = "Active tenant roots",
                        icon = Icons.Default.Add,
                        modifier = Modifier.weight(1f)
                    )
                    PublifyMetricCard(
                        title = "AI Audit Logs",
                        value = "${data.aiLogs.size}",
                        subtitle = "Rp ${data.aiLogs.sumOf { it.estimatedCostIdr }} tracked",
                        icon = Icons.Default.Add,
                        accent = PublifyThemes.WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Text("Tenant Workspaces", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items(data.workspaces, key = { it.id }) { ws ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ws.name, style = MaterialTheme.typography.titleSmall)
                            PublifyStatusPill(label = ws.planTier, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            "Owner: ${ws.ownerId.take(12)}... • Seats: ${ws.memberUids.size}/${ws.maxMembers} • AI: ${ws.aiQuotaUsed}/${ws.aiQuotaLimit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
