package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ProjectTask
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.Workspace
import com.example.ui.components.PublifyEmptyState
import com.example.ui.components.PublifyStatusPill
import com.example.ui.theme.PublifyThemes
import com.example.ui.viewmodel.PublifyWorkspaceData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    data: PublifyWorkspaceData,
    onCreateProject: (Workspace, brandId: String, name: String, description: String?, dueEpochMs: Long) -> Unit,
    onCreateTask: (
        Workspace,
        projectId: String,
        title: String,
        description: String?,
        assigneeName: String,
        priority: String,
        dueEpochMs: Long,
        checklistTotal: Long,
        linkedPostId: String?
    ) -> Unit,
    onUpdateTaskStatus: (workspaceId: String, taskId: String, status: String, checklistDone: Long?) -> Unit
) {
    val ws = data.activeWorkspace ?: return
    var viewTab by remember { mutableIntStateOf(0) } // 0 = Board, 1 = List, 2 = Timeline
    var showNewProjectDialog by remember { mutableStateOf(false) }
    var showNewTaskDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Projects & Tasks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "${data.projects.size} projects • ${data.tasks.size} tasks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showNewProjectDialog = true }, modifier = Modifier.testTag("new_project_button")) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Project")
                }
                Button(
                    onClick = { showNewTaskDialog = true },
                    enabled = data.projects.isNotEmpty() || true,
                    modifier = Modifier.testTag("new_task_button")
                ) {
                    Text("+ Task")
                }
            }
        }

        SecondaryTabRow(selectedTabIndex = viewTab) {
            Tab(selected = viewTab == 0, onClick = { viewTab = 0 }, text = { Text("Kanban") })
            Tab(selected = viewTab == 1, onClick = { viewTab = 1 }, text = { Text("List") })
            Tab(selected = viewTab == 2, onClick = { viewTab = 2 }, text = { Text("Timeline") })
        }

        if (data.tasks.isEmpty() && data.projects.isEmpty()) {
            Column(modifier = Modifier.padding(16.dp)) {
                PublifyEmptyState(
                    icon = Icons.Default.FolderOpen,
                    title = "Monday-Style Work Management",
                    subtitle = "Organize campaign sprints, creative reviews, and publishing deliverables.",
                    ctaLabel = "Create First Project",
                    onCtaClick = { showNewProjectDialog = true }
                )
            }
        } else {
            when (viewTab) {
                0 -> KanbanBoardView(ws, data.tasks, onUpdateTaskStatus)
                1 -> TaskListView(ws, data, onUpdateTaskStatus)
                2 -> TimelineView(data.tasks)
            }
        }
    }

    if (showNewProjectDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewProjectDialog = false },
            title = { Text("New Project") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Project Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onCreateProject(
                            ws,
                            data.brands.firstOrNull()?.id ?: "default",
                            name,
                            desc,
                            System.currentTimeMillis() + 7L * 86_400_000L
                        )
                        showNewProjectDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewProjectDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showNewTaskDialog) {
        var title by remember { mutableStateOf("") }
        var assignee by remember { mutableStateOf(data.userProfile?.displayName ?: "Team Member") }
        var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
        val projectId = data.projects.firstOrNull()?.id ?: "general"

        AlertDialog(
            onDismissRequest = { showNewTaskDialog = false },
            title = { Text("New Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = assignee,
                        onValueChange = { assignee = it },
                        label = { Text("Assignee") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TaskPriority.entries.forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onCreateTask(
                            ws,
                            projectId,
                            title,
                            null,
                            assignee,
                            priority.name,
                            System.currentTimeMillis() + 3L * 86_400_000L,
                            3L,
                            data.posts.firstOrNull()?.id
                        )
                        showNewTaskDialog = false
                    }
                }) { Text("Add Task") }
            },
            dismissButton = {
                TextButton(onClick = { showNewTaskDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun KanbanBoardView(
    workspace: Workspace,
    tasks: List<ProjectTask>,
    onUpdateTaskStatus: (String, String, String, Long?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(TaskStatus.entries) { columnStatus ->
            val colTasks = tasks.filter { it.status == columnStatus.name }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.width(290.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(columnStatus.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        PublifyStatusPill(label = "${colTasks.size}", color = MaterialTheme.colorScheme.primary)
                    }
                    colTasks.forEach { task ->
                        TaskItemCard(workspace, task, onUpdateTaskStatus)
                    }
                    if (colTasks.isEmpty()) {
                        Text(
                            "No tasks in ${columnStatus.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskListView(
    workspace: Workspace,
    data: PublifyWorkspaceData,
    onUpdateTaskStatus: (String, String, String, Long?) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(data.projects, key = { it.id }) { proj ->
            val projTasks = data.tasks.filter { it.projectId == proj.id }
            val done = projTasks.count { it.status == TaskStatus.DONE.name }
            val pct = if (projTasks.isNotEmpty()) done.toFloat() / projTasks.size.toFloat() else 0f
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(proj.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)))
                    Spacer(Modifier.height(4.dp))
                    Text("$done / ${projTasks.size} completed", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        items(data.tasks, key = { it.id }) { task ->
            TaskItemCard(workspace, task, onUpdateTaskStatus)
        }
    }
}

@Composable
private fun TimelineView(tasks: List<ProjectTask>) {
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(tasks.sortedBy { it.dueEpochMs }, key = { it.id }) { task ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(task.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Due: ${if (task.dueEpochMs > 0L) fmt.format(Date(task.dueEpochMs)) else "No date"} • ${task.assigneeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PublifyStatusPill(label = task.status.replace('_', ' '), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun TaskItemCard(
    workspace: Workspace,
    task: ProjectTask,
    onUpdateTaskStatus: (String, String, String, Long?) -> Unit
) {
    val nextStatus = when (task.status) {
        TaskStatus.TODO.name -> TaskStatus.IN_PROGRESS
        TaskStatus.IN_PROGRESS.name -> TaskStatus.REVIEW
        TaskStatus.REVIEW.name -> TaskStatus.DONE
        else -> TaskStatus.TODO
    }
    val statusColor = when (task.status) {
        TaskStatus.DONE.name -> PublifyThemes.SuccessGreen
        TaskStatus.REVIEW.name -> PublifyThemes.WarningAmber
        TaskStatus.IN_PROGRESS.name -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(task.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                PublifyStatusPill(label = task.priority, color = statusColor)
            }
            Text(
                "${task.assigneeName} • Checklist ${task.checklistDone}/${task.checklistTotal}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        onUpdateTaskStatus(workspace.id, task.id, nextStatus.name, null)
                    }
                ) {
                    Text("Move -> ${nextStatus.label}")
                }
                if (task.checklistDone < task.checklistTotal) {
                    TextButton(
                        onClick = {
                            onUpdateTaskStatus(workspace.id, task.id, task.status, task.checklistDone + 1L)
                        }
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("+1 Check")
                    }
                }
            }
        }
    }
}
