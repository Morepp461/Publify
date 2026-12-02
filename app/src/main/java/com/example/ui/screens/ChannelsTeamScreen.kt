package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SocialAccountStatus
import com.example.data.model.SocialPlatformRegistry
import com.example.data.model.Workspace
import com.example.data.model.WorkspaceRole
import com.example.ui.components.PublifyStatusPill
import com.example.ui.theme.PublifyThemes
import com.example.ui.viewmodel.PublifyWorkspaceData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChannelsTeamScreen(
    data: PublifyWorkspaceData,
    onConnectAccount: (Workspace, currentCount: Int, brandId: String, platform: String, handle: String, displayName: String) -> Unit,
    onUpdateAccountStatus: (workspaceId: String, accountId: String, status: SocialAccountStatus) -> Unit,
    onCreateBrand: (Workspace, name: String, desc: String?, hashtags: String?, colorHex: String?) -> Unit,
    onInviteMember: (Workspace, currentMemberCount: Int, email: String, displayName: String, role: WorkspaceRole) -> Unit,
    onRemoveMember: (workspaceId: String, memberId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ws = data.activeWorkspace ?: return
    var subTab by remember { mutableIntStateOf(0) }
    var showConnectDialog by remember { mutableStateOf(false) }
    var showBrandDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Channels, Brands & Team") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            SecondaryTabRow(selectedTabIndex = subTab) {
                Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Channels (${data.socialAccounts.size})") })
                Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Brands (${data.brands.size})") })
                Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text("Team (${data.members.size}/${ws.maxMembers})") })
            }

            when (subTab) {
                0 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("11 Target Platforms & OAuth Status", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Button(onClick = { showConnectDialog = true }, modifier = Modifier.testTag("connect_channel_button")) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    }

                    items(data.socialAccounts, key = { it.id }) { acct ->
                        val color = when (acct.status) {
                            SocialAccountStatus.CONNECTED.name -> PublifyThemes.SuccessGreen
                            SocialAccountStatus.REVOKED.name -> PublifyThemes.DangerRed
                            else -> PublifyThemes.WarningAmber
                        }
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
                                    Text("${acct.platform} • ${acct.handle}", style = MaterialTheme.typography.titleSmall)
                                    PublifyStatusPill(label = acct.status.replace('_', ' '), color = color)
                                }
                                Text(
                                    "Mode: ${acct.connectionMode} • Scopes: ${acct.grantedScopes ?: "Pending OAuth"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (acct.status != SocialAccountStatus.REVOKED.name) {
                                        OutlinedButton(onClick = {
                                            onUpdateAccountStatus(ws.id, acct.id, SocialAccountStatus.REVOKED)
                                        }) { Text("Revoke") }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        Text("Platform Capability & API Audit Reference", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    items(SocialPlatformRegistry.allPlatforms) { spec ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(spec.name, style = MaterialTheme.typography.titleSmall)
                                    PublifyStatusPill(label = spec.defaultMode.label, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(spec.apiLimitationNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                1 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(onClick = { showBrandDialog = true }, modifier = Modifier.fillMaxWidth().testTag("new_brand_button")) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Add Brand")
                        }
                    }
                    items(data.brands, key = { it.id }) { brand ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(brand.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                brand.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                brand.defaultHashtags?.let {
                                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                2 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Seat Capacity: ${data.members.size} / ${ws.maxMembers} (${ws.planTier})", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Pro plan supports 1 Owner + up to 6 invited members (7 total). Owner inherits all permissions.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = { showInviteDialog = true },
                            enabled = data.members.size < ws.maxMembers,
                            modifier = Modifier.fillMaxWidth().testTag("invite_member_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (data.members.size < ws.maxMembers) "Invite Team Member" else "Member Limit Reached")
                        }
                    }
                    items(data.members, key = { it.id }) { member ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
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
                                    Text(member.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text("${member.email} • ${member.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                PublifyStatusPill(label = member.role, color = MaterialTheme.colorScheme.primary)
                                if (member.role != WorkspaceRole.OWNER.name) {
                                    IconButton(onClick = { onRemoveMember(ws.id, member.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove member")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConnectDialog) {
        var selectedPlatform by remember { mutableStateOf("Instagram") }
        var handle by remember { mutableStateOf("") }
        var displayName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showConnectDialog = false },
            title = { Text("Add Social Channel") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SocialPlatformRegistry.allPlatforms.take(6).forEach { p ->
                            FilterChip(selected = selectedPlatform == p.name, onClick = { selectedPlatform = p.name }, label = { Text(p.name) })
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SocialPlatformRegistry.allPlatforms.drop(6).forEach { p ->
                            FilterChip(selected = selectedPlatform == p.name, onClick = { selectedPlatform = p.name }, label = { Text(p.name) })
                        }
                    }
                    OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("@handle or Channel ID") }, singleLine = true)
                    OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Account Display Name") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (handle.isNotBlank()) {
                        onConnectAccount(
                            ws,
                            data.socialAccounts.size,
                            data.brands.firstOrNull()?.id ?: "default",
                            selectedPlatform,
                            handle,
                            displayName
                        )
                        showConnectDialog = false
                    }
                }) { Text("Save Channel") }
            },
            dismissButton = { TextButton(onClick = { showConnectDialog = false }) { Text("Cancel") } }
        )
    }

    if (showBrandDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var tags by remember { mutableStateOf("#brand") }
        AlertDialog(
            onDismissRequest = { showBrandDialog = false },
            title = { Text("New Brand") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Brand Name") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("Default Hashtags") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onCreateBrand(ws, name, desc, tags, "#168BDB")
                        showBrandDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showBrandDialog = false }) { Text("Cancel") } }
        )
    }

    if (showInviteDialog) {
        var email by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(WorkspaceRole.EDITOR) }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("Invite Team Member") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WorkspaceRole.entries.filter { it != WorkspaceRole.OWNER }.forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (email.contains("@")) {
                        onInviteMember(ws, data.members.size, email, name, role)
                        showInviteDialog = false
                    }
                }) { Text("Send Invite") }
            },
            dismissButton = { TextButton(onClick = { showInviteDialog = false }) { Text("Cancel") } }
        )
    }
}
