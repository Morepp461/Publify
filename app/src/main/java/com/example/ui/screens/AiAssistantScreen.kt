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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.example.ui.components.PublifyStatusPill
import com.example.ui.theme.PublifyThemes
import com.example.ui.viewmodel.AiUiState
import com.example.ui.viewmodel.PublifyWorkspaceData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    data: PublifyWorkspaceData,
    aiState: AiUiState,
    onRunPrompt: (workspace: Workspace, prompt: String, requestType: String, preferPaid: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ws = data.activeWorkspace ?: return
    var prompt by remember { mutableStateOf("") }
    var usePaygPaid by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publify AI Assistant") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Provider: Firebase AI Logic (Gemini 3.8 Flash)", style = MaterialTheme.typography.labelLarge)
                            PublifyStatusPill(label = "${ws.aiQuotaUsed}/${ws.aiQuotaLimit}", color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            "Free quota is consumed first. Paid PAYG (Business/Enterprise) never activates silently.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Use Paid PAYG Mode (Rp 250/req est.)", style = MaterialTheme.typography.bodySmall)
                            Switch(checked = usePaygPaid, onCheckedChange = { usePaygPaid = it })
                        }
                    }
                }
            }

            item {
                Text("Quick Strategy Templates", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "7-Day Content Plan" to "Create a 7-day cross-platform content calendar for ${ws.name} covering Instagram, TikTok, and LinkedIn.",
                        "Campaign Ideas" to "Propose 3 creative marketing campaign concepts with measurable KPIs for ${ws.name}.",
                        "Rewrite & Tone" to "Rewrite our product launch announcement in 3 tones: Executive, Playful, and Educational."
                    ).forEach { (label, preset) ->
                        AssistChip(
                            onClick = { prompt = preset },
                            label = { Text(label) },
                            leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Ask Publify AI (captions, strategy, ideas, analysis)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("ai_prompt_input")
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (prompt.isNotBlank()) {
                            onRunPrompt(ws, prompt, "ASSISTANT_CHAT", usePaygPaid)
                        }
                    },
                    enabled = aiState !is AiUiState.Loading && aiState !is AiUiState.Streaming,
                    modifier = Modifier.fillMaxWidth().testTag("ai_send_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate with Gemini")
                }
            }

            item {
                when (aiState) {
                    is AiUiState.Idle -> Unit
                    is AiUiState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Thinking with Gemini 3.8 Flash...")
                        }
                    }
                    is AiUiState.Streaming -> {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(aiState.text, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    is AiUiState.Success -> {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                PublifyStatusPill(label = "AI RESPONSE", color = PublifyThemes.SuccessGreen)
                                Spacer(Modifier.height(8.dp))
                                Text(aiState.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    is AiUiState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            if (data.aiLogs.isNotEmpty()) {
                item {
                    Text("Usage & Cost Audit History", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(data.aiLogs.take(10), key = { it.id }) { log ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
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
                                Text(log.requestType, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "${log.model} • ~${log.estimatedTokens} tok • Rp ${log.estimatedCostIdr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            PublifyStatusPill(
                                label = log.outcome,
                                color = if (log.outcome == "SUCCESS") PublifyThemes.SuccessGreen else PublifyThemes.DangerRed
                            )
                        }
                    }
                }
            }
        }
    }
}
