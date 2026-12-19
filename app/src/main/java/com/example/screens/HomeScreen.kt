package com.example.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.Upcoming
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.models.Task
import com.example.ui.theme.DeepIndigoPrimary
import com.example.ui.theme.PriorityMediumBg
import com.example.ui.theme.PriorityMediumText
import com.example.ui.theme.RoyalBlueAccent
import com.example.ui.theme.SoftIndigoContainer
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.utils.DateUtils
import com.example.widgets.StatCard
import com.example.widgets.TaskCard

/**
 * StudyMate Home Dashboard Screen.
 * Displays:
 * - Welcome message + Current Date
 * - Live calculated statistics: Total Tasks, Pending Tasks, Completed Tasks
 * - Academic completion progress overview with hero visual
 * - In-Memory storage notice banner (Stage 1 requirement)
 * - Upcoming Deadlines (Pending tasks sorted by earliest deadline)
 * - Recently Created Tasks (Tasks sorted by creation timestamp descending)
 */
@Composable
fun HomeScreen(
    tasks: List<Task>,
    studentName: String,
    compactCards: Boolean,
    onTaskClick: (Task) -> Unit,
    onToggleStatus: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToAddTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Live calculated dashboard statistics from actual List<Task>
    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.isCompleted }
    val pendingTasks = tasks.count { !it.isCompleted }
    val completionFraction = if (totalTasks > 0) completedTasks.toFloat() / totalTasks.toFloat() else 0f
    val completionPercentage = (completionFraction * 100).toInt()

    // Upcoming deadlines: pending tasks sorted by earliest deadline first
    val upcomingTasks = tasks
        .filter { !it.isCompleted }
        .sortedBy { it.deadlineMillis }
        .take(3)

    // Recently created tasks: sorted by createdAt timestamp descending
    val recentTasks = tasks
        .sortedByDescending { it.createdAt }
        .take(3)

    var showMemoryBanner by rememberSaveable { mutableStateOf(true) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .testTag("home_dashboard_list"),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Welcome Header & Current Date
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = DateUtils.getFormattedCurrentDate().uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Welcome, $studentName 👋",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Organize and track your academic milestones.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onNavigateToAddTask,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_quick_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Task",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Task", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // 2. Hero Progress Card with Illustration
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepIndigoPrimary, RoyalBlueAccent)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1.3f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "STUDY PROGRESS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = if (totalTasks == 0) {
                                        "Ready to start your semester!"
                                    } else if (pendingTasks == 0) {
                                        "All $totalTasks tasks completed!"
                                    } else {
                                        "$completedTasks of $totalTasks tasks completed ($completionPercentage%)"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )

                                LinearProgressIndicator(
                                    progress = { completionFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(0xFF38BDF8),
                                    trackColor = Color.White.copy(alpha = 0.25f)
                                )

                                Text(
                                    text = if (pendingTasks > 0) {
                                        "$pendingTasks pending academic ${if (pendingTasks == 1) "task" else "tasks"} remaining"
                                    } else {
                                        "Great job staying on top of your coursework!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Image(
                                painter = painterResource(id = R.drawable.img_study_hero_1793371382564),
                                contentDescription = "Study planner illustration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        }
                    }
                }
            }

            // 3. Automatic Dashboard Statistics Row (Total, Pending, Completed)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = "Total Tasks",
                        count = totalTasks,
                        icon = Icons.Outlined.Assignment,
                        accentColor = DeepIndigoPrimary,
                        containerColor = SoftIndigoContainer,
                        modifier = Modifier.weight(1f),
                        testTag = "stat_total_tasks"
                    )
                    StatCard(
                        label = "Pending",
                        count = pendingTasks,
                        icon = Icons.Outlined.PendingActions,
                        accentColor = PriorityMediumText,
                        containerColor = PriorityMediumBg,
                        modifier = Modifier.weight(1f),
                        testTag = "stat_pending_tasks"
                    )
                    StatCard(
                        label = "Completed",
                        count = completedTasks,
                        icon = Icons.Outlined.CheckCircle,
                        accentColor = StatusCompletedText,
                        containerColor = StatusCompletedBg,
                        modifier = Modifier.weight(1f),
                        testTag = "stat_completed_tasks"
                    )
                }
            }

            // 4. Stage 1 In-Memory Storage Notice Banner
            if (showMemoryBanner) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("in_memory_notice_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Storage Notice",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "In-Memory Storage Mode (Stage 1)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Tasks are stored in an in-memory List<Task> for this session and will reset when the app process restarts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { showMemoryBanner = false },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Dismiss notice",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Upcoming Deadlines Section
            item {
                SectionHeader(
                    title = "Upcoming Deadlines",
                    subtitle = "Earliest pending coursework",
                    icon = Icons.Outlined.Upcoming,
                    onSeeAllClick = onNavigateToTasks
                )
            }

            if (upcomingTasks.isEmpty()) {
                item {
                    EmptyDashboardCard(
                        title = "No Pending Deadlines!",
                        message = if (totalTasks == 0) {
                            "You haven't added any academic tasks yet. Tap 'New Task' to schedule your first assignment or exam."
                        } else {
                            "All your scheduled academic tasks are marked as Completed."
                        },
                        onActionClick = onNavigateToAddTask
                    )
                }
            } else {
                items(upcomingTasks, key = { "upcoming_${it.id}" }) { task ->
                    TaskCard(
                        task = task,
                        onTaskClick = onTaskClick,
                        onToggleStatus = onToggleStatus,
                        onEditClick = onEditTask,
                        onDeleteClick = onDeleteTask,
                        compactMode = compactCards
                    )
                }
            }

            // 6. Recently Created Tasks Section
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeader(
                    title = "Recently Created Tasks",
                    subtitle = "Latest additions to your study plan",
                    icon = Icons.Outlined.History,
                    onSeeAllClick = onNavigateToTasks
                )
            }

            if (recentTasks.isEmpty()) {
                item {
                    EmptyDashboardCard(
                        title = "Your Task List is Empty",
                        message = "Create tasks for assignments, lab reports, quizzes, presentations, or projects.",
                        onActionClick = onNavigateToAddTask
                    )
                }
            } else {
                items(recentTasks, key = { "recent_${it.id}" }) { task ->
                    TaskCard(
                        task = task,
                        onTaskClick = onTaskClick,
                        onToggleStatus = onToggleStatus,
                        onEditClick = onEditTask,
                        onDeleteClick = onDeleteTask,
                        compactMode = compactCards
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        TextButton(
            onClick = onSeeAllClick,
            modifier = Modifier.testTag("see_all_${title.lowercase().replace(" ", "_")}")
        ) {
            Text("See All", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = "See all tasks",
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun EmptyDashboardCard(
    title: String,
    message: String,
    onActionClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.EventAvailable,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onActionClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Academic Task")
            }
        }
    }
}
