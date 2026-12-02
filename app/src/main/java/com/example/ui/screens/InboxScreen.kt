package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Workspace
import com.example.ui.components.PublifyEmptyState
import com.example.ui.components.PublifyStatusPill
import com.example.ui.l10n.PublifyStrings
import com.example.ui.theme.PublifyThemes
import com.example.ui.viewmodel.PublifyWorkspaceData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    data: PublifyWorkspaceData,
    strings: PublifyStrings,
    onAddListeningAndAnalyze: (Workspace, platform: String, sourceType: String, handle: String, content: String, keyword: String?) -> Unit,
    onMarkRead: (workspaceId: String, itemId: String, unread: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ws = data.activeWorkspace ?: return
    var filterSentiment by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(data.inboxItems, filterSentiment, searchQuery) {
        data.inboxItems.filter { item ->
            (filterSentiment == "ALL" || item.sentiment == filterSentiment) &&
                (searchQuery.isBlank() ||
                    item.content.contains(searchQuery, ignoreCase = true) ||
                    item.authorHandle.contains(searchQuery, ignoreCase = true))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.inboxTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_listening_button")) {
                        Icon(Icons.Default.Add, contentDescription = "Analyze Mention")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            // Mandatory Read-Only Policy Banner
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(strings.readOnlyInboxNotice, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search mentions, comments, or @handles") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL", "POSITIVE", "NEUTRAL", "NEGATIVE").forEach { sent ->
                        FilterChip(
                            selected = filterSentiment == sent,
                            onClick = { filterSentiment = sent },
                            label = { Text(sent) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    PublifyEmptyState(
                        icon = Icons.Default.Inbox,
                        title = "Read-Only Inbox & Social Listening",
                        subtitle = "Log a brand mention or comment to classify sentiment with Gemini AI (no DM/reply controls).",
                        ctaLabel = "Analyze Interaction",
                        onCtaClick = { showAddDialog = true }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    val sentColor = when (item.sentiment) {
                        "POSITIVE" -> PublifyThemes.SuccessGreen
                        "NEGATIVE" -> PublifyThemes.DangerRed
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.unread) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${item.platform} • ${item.authorHandle}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                PublifyStatusPill(
                                    label = "${item.sentiment} ${(item.confidence * 100).toInt()}%",
                                    color = sentColor
                                )
                            }
                            Text(item.content, style = MaterialTheme.typography.bodyMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Source: ${item.sourceType} • AI-assisted sentiment",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(onClick = { onMarkRead(ws.id, item.id, !item.unread) }) {
                                    Text(if (item.unread) "Mark Read" else "Mark Unread")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var platform by remember { mutableStateOf("Instagram") }
        var handle by remember { mutableStateOf("@customer") }
        var content by remember { mutableStateOf("") }
        var keyword by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Monitor Mention & Classify Sentiment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = platform, onValueChange = { platform = it }, label = { Text("Platform") }, singleLine = true)
                    OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("Author Handle") }, singleLine = true)
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Message / Mention Text") }, minLines = 2)
                    OutlinedTextField(value = keyword, onValueChange = { keyword = it }, label = { Text("Listening Keyword (Optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (content.isNotBlank()) {
                        onAddListeningAndAnalyze(ws, platform, "MENTION", handle, content, keyword)
                        showAddDialog = false
                    }
                }) { Text("Save & Analyze") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
