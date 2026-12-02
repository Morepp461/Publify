package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PostStatus
import com.example.data.model.SocialPlatformRegistry
import com.example.data.model.Workspace
import com.example.ui.components.PublifyEmptyState
import com.example.ui.components.PublifyMetricCard
import com.example.ui.components.PublifyStatusPill
import com.example.ui.theme.PublifyThemes
import com.example.ui.viewmodel.PublifyWorkspaceData

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    data: PublifyWorkspaceData,
    onCreateCampaign: (Workspace, brandId: String, name: String, objective: String, targetAudience: String?, budgetIdr: Long, platforms: List<String>) -> Unit,
    onExportReport: (android.content.Context, Workspace, dateRange: String, format: String) -> Unit,
    onAskAiInsights: (String) -> Unit
) {
    val ws = data.activeWorkspace ?: return
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) }
    var dateRange by remember { mutableStateOf("30D") }
    var showCampaignDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Insights") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Campaigns") })
            Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text("Reports") })
        }

        when (subTab) {
            0 -> {
                val totalFollowers = data.socialAccounts.sumOf { it.followersCount }
                val avgEngagement = if (data.socialAccounts.isNotEmpty()) {
                    data.socialAccounts.map { it.engagementRate }.average()
                } else 0.0
                val publishedCount = data.posts.count { it.status == PostStatus.PUBLISHED.name }
                val scheduledCount = data.posts.count { it.status == PostStatus.SCHEDULED.name }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("7D", "30D", "90D", "6M", "1Y").forEach { range ->
                                FilterChip(
                                    selected = dateRange == range,
                                    onClick = { dateRange = range },
                                    label = { Text(range) }
                                )
                            }
                        }
                    }

                    // Honest API Data Limitation Disclosure
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Metrics reflect verified workspace posts & connected channels. Live external follower/reach sync activates per channel once OAuth App Review is completed.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            PublifyMetricCard(
                                title = "Connected Followers",
                                value = "$totalFollowers",
                                subtitle = "${data.socialAccounts.size} channels",
                                icon = Icons.Default.BarChart,
                                modifier = Modifier.weight(1f)
                            )
                            PublifyMetricCard(
                                title = "Avg Engagement",
                                value = String.format("%.2f%%", avgEngagement),
                                subtitle = "$publishedCount published • $scheduledCount queued",
                                icon = Icons.Default.Campaign,
                                accent = PublifyThemes.SuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Platform Distribution Chart via Compose Canvas
                    item {
                        val countsByPlatform = SocialPlatformRegistry.allPlatforms.map { spec ->
                            spec.name to data.posts.count { spec.name in it.destinations }
                        }.filter { it.second > 0 }.ifEmpty {
                            listOf("Instagram" to 0, "TikTok" to 0, "LinkedIn" to 0, "YouTube" to 0)
                        }
                        val barColor = MaterialTheme.colorScheme.primary
                        val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Cross-Platform Content Volume ($dateRange)", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(12.dp))
                                val maxVal = (countsByPlatform.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                                Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                                    val barCount = countsByPlatform.size
                                    val slotWidth = size.width / barCount
                                    val barWidth = (slotWidth * 0.55f).coerceAtMost(64f)
                                    countsByPlatform.forEachIndexed { idx, (_, count) ->
                                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                                        drawRoundRect(
                                            color = trackColor,
                                            topLeft = Offset(left, 0f),
                                            size = Size(barWidth, size.height),
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                        val fillHeight = (count.toFloat() / maxVal.toFloat()) * size.height
                                        if (fillHeight > 0f) {
                                            drawRoundRect(
                                                color = barColor,
                                                topLeft = Offset(left, size.height - fillHeight),
                                                size = Size(barWidth, fillHeight),
                                                cornerRadius = CornerRadius(12f, 12f)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    countsByPlatform.forEach { (platform, count) ->
                                        Text(
                                            "${platform.take(4)} ($count)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                onAskAiInsights(
                                    "Analyze this Publify workspace performance ($dateRange): " +
                                        "${data.posts.size} total posts ($publishedCount published, $scheduledCount scheduled), " +
                                        "${data.socialAccounts.size} connected channels, ${data.campaigns.size} campaigns. " +
                                        "Provide honest actionable recommendations and disclose any missing live channel data."
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Generate AI Performance Summary")
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Marketing Campaigns", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(onClick = { showCampaignDialog = true }, modifier = Modifier.testTag("new_campaign_button")) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Campaign")
                            }
                        }
                    }
                    if (data.campaigns.isEmpty()) {
                        item {
                            PublifyEmptyState(
                                icon = Icons.Default.Campaign,
                                title = "No Campaigns Yet",
                                subtitle = "Group multi-channel content, team members, and goals under a campaign (paid ad execution excluded).",
                                ctaLabel = "Create Campaign",
                                onCtaClick = { showCampaignDialog = true }
                            )
                        }
                    } else {
                        items(data.campaigns, key = { it.id }) { campaign ->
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
                                        Text(campaign.name, style = MaterialTheme.typography.titleSmall)
                                        PublifyStatusPill(label = campaign.status, color = PublifyThemes.SuccessGreen)
                                    }
                                    Text(campaign.objective, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "Channels: ${campaign.platforms.joinToString(", ")} • Budget Ref: Rp ${campaign.budgetIdr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Text("Export & Share Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Generate real PDF or CSV snapshots of workspace performance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onExportReport(context, ws, dateRange, "PDF") },
                                modifier = Modifier.weight(1f).testTag("export_pdf_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Export PDF")
                            }
                            OutlinedButton(
                                onClick = { onExportReport(context, ws, dateRange, "CSV") },
                                modifier = Modifier.weight(1f).testTag("export_csv_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Export CSV")
                            }
                        }
                    }
                    items(data.reports, key = { it.id }) { report ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(report.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    PublifyStatusPill(label = report.format, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(report.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCampaignDialog) {
        var name by remember { mutableStateOf("") }
        var objective by remember { mutableStateOf("") }
        var budget by remember { mutableStateOf("5000000") }
        val platforms = remember { mutableStateListOf("Instagram", "TikTok") }

        AlertDialog(
            onDismissRequest = { showCampaignDialog = false },
            title = { Text("Create Campaign") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Campaign Name") }, singleLine = true)
                    OutlinedTextField(value = objective, onValueChange = { objective = it }, label = { Text("Objective") }, minLines = 2)
                    OutlinedTextField(value = budget, onValueChange = { budget = it.filter(Char::isDigit) }, label = { Text("Planned Budget (IDR)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank() && objective.isNotBlank()) {
                        onCreateCampaign(
                            ws,
                            data.brands.firstOrNull()?.id ?: "default",
                            name,
                            objective,
                            null,
                            budget.toLongOrNull() ?: 0L,
                            platforms.toList()
                        )
                        showCampaignDialog = false
                    }
                }) { Text("Launch") }
            },
            dismissButton = {
                TextButton(onClick = { showCampaignDialog = false }) { Text("Cancel") }
            }
        )
    }
}
