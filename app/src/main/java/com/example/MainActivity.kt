package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.models.Task
import com.example.screens.AddEditTaskScreen
import com.example.screens.HomeScreen
import com.example.screens.SettingsScreen
import com.example.screens.TaskDetailSheet
import com.example.screens.TaskListScreen
import com.example.ui.theme.StudyMateTheme
import com.example.utils.DateUtils
import com.example.widgets.DeleteTaskConfirmDialog
import kotlinx.coroutines.launch

/**
 * Navigation tabs for the StudyMate Bottom Navigation Bar.
 */
enum class StudyMateSection(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TASKS("Tasks", Icons.Filled.Checklist, Icons.Outlined.Checklist, "nav_tasks"),
    ADD_TASK("Add Task", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline, "nav_add_task"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }

            StudyMateTheme(darkTheme = isDarkTheme) {
                StudyMateApp(
                    darkTheme = isDarkTheme,
                    onDarkThemeChange = { isDarkTheme = it }
                )
            }
        }
    }
}

@Composable
fun StudyMateApp(
    darkTheme: Boolean = false,
    onDarkThemeChange: (Boolean) -> Unit = {}
) {
    // Shared In-Memory Task List (List<Task>) used by all screens.
    // All changes immediately trigger UI recomposition and recalculate dashboard statistics.
    val tasks = remember {
        mutableStateListOf<Task>().apply {
            addAll(DateUtils.getInitialSampleTasks())
        }
    }

    var currentSection by rememberSaveable { mutableStateOf(StudyMateSection.HOME) }
    var studentName by rememberSaveable { mutableStateOf("CSE Student") }
    var compactCards by rememberSaveable { mutableStateOf(false) }

    // Selected task for viewing full details or editing/deleting
    var selectedTaskForDetailId by rememberSaveable { mutableStateOf<String?>(null) }
    var taskToEditId by rememberSaveable { mutableStateOf<String?>(null) }
    var taskToDeleteId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedTaskForDetail = tasks.find { it.id == selectedTaskForDetailId }
    val taskToEdit = tasks.find { it.id == taskToEditId }
    val taskToDelete = tasks.find { it.id == taskToDeleteId }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val showFeedback: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Handle Android Back press on non-Home sections
    BackHandler(enabled = currentSection != StudyMateSection.HOME) {
        if (taskToEditId != null) {
            taskToEditId = null
            currentSection = StudyMateSection.TASKS
        } else {
            currentSection = StudyMateSection.HOME
        }
    }

    // Task operations mutating the shared in-memory List<Task>
    val handleSaveOrUpdateTask: (Task) -> Unit = { savedTask ->
        val existingIndex = tasks.indexOfFirst { it.id == savedTask.id }
        if (existingIndex >= 0) {
            tasks[existingIndex] = savedTask
            showFeedback("Task \"${savedTask.title}\" updated")
        } else {
            tasks.add(0, savedTask)
            showFeedback("Task \"${savedTask.title}\" added to StudyMate")
        }
        taskToEditId = null
        currentSection = StudyMateSection.TASKS
    }

    val handleToggleTaskStatus: (Task) -> Unit = { task ->
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index >= 0) {
            val updated = task.copy(isCompleted = !task.isCompleted)
            tasks[index] = updated
            val newStatus = if (updated.isCompleted) "Completed" else "Pending"
            showFeedback("Marked \"${updated.title}\" as $newStatus")
        }
    }

    val handleInitiateEditTask: (Task) -> Unit = { task ->
        selectedTaskForDetailId = null
        taskToEditId = task.id
        currentSection = StudyMateSection.ADD_TASK
    }

    val handleInitiateDeleteTask: (Task) -> Unit = { task ->
        taskToDeleteId = task.id
    }

    val pendingCount = tasks.count { !it.isCompleted }
    val configuration = LocalConfiguration.current
    val isExpandedScreen = configuration.screenWidthDp >= 720

    // Delete Confirmation Dialog
    if (taskToDelete != null) {
        DeleteTaskConfirmDialog(
            task = taskToDelete,
            onConfirmDelete = {
                val deletedTitle = taskToDelete.title
                tasks.removeAll { it.id == taskToDelete.id }
                if (selectedTaskForDetailId == taskToDelete.id) {
                    selectedTaskForDetailId = null
                }
                if (taskToEditId == taskToDelete.id) {
                    taskToEditId = null
                }
                taskToDeleteId = null
                showFeedback("Deleted \"$deletedTitle\"")
            },
            onDismiss = {
                taskToDeleteId = null
            }
        )
    }

    // Complete Task Details Modal Bottom Sheet
    if (selectedTaskForDetail != null) {
        TaskDetailSheet(
            task = selectedTaskForDetail,
            onDismiss = { selectedTaskForDetailId = null },
            onToggleStatus = handleToggleTaskStatus,
            onEditTask = handleInitiateEditTask,
            onDeleteTask = handleInitiateDeleteTask
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!isExpandedScreen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.testTag("bottom_navigation_bar")
                ) {
                    StudyMateSection.entries.forEach { section ->
                        val selected = currentSection == section
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (section == StudyMateSection.ADD_TASK && currentSection != StudyMateSection.ADD_TASK) {
                                    taskToEditId = null
                                }
                                currentSection = section
                            },
                            icon = {
                                if (section == StudyMateSection.TASKS && pendingCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ) {
                                                Text(pendingCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) section.selectedIcon else section.unselectedIcon,
                                            contentDescription = section.title
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (selected) section.selectedIcon else section.unselectedIcon,
                                        contentDescription = section.title
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = if (section == StudyMateSection.ADD_TASK && taskToEdit != null) {
                                        "Edit Task"
                                    } else {
                                        section.title
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(section.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isExpandedScreen) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("navigation_rail")
                ) {
                    StudyMateSection.entries.forEach { section ->
                        val selected = currentSection == section
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (section == StudyMateSection.ADD_TASK && currentSection != StudyMateSection.ADD_TASK) {
                                    taskToEditId = null
                                }
                                currentSection = section
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) section.selectedIcon else section.unselectedIcon,
                                    contentDescription = section.title
                                )
                            },
                            label = { Text(section.title) },
                            modifier = Modifier.testTag(section.testTag)
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Crossfade(
                    targetState = currentSection,
                    label = "screen_transition"
                ) { section ->
                    when (section) {
                        StudyMateSection.HOME -> {
                            HomeScreen(
                                tasks = tasks,
                                studentName = studentName.ifBlank { "Student" },
                                compactCards = compactCards,
                                onTaskClick = { selectedTaskForDetailId = it.id },
                                onToggleStatus = handleToggleTaskStatus,
                                onEditTask = handleInitiateEditTask,
                                onDeleteTask = handleInitiateDeleteTask,
                                onNavigateToTasks = { currentSection = StudyMateSection.TASKS },
                                onNavigateToAddTask = {
                                    taskToEditId = null
                                    currentSection = StudyMateSection.ADD_TASK
                                }
                            )
                        }

                        StudyMateSection.TASKS -> {
                            TaskListScreen(
                                tasks = tasks,
                                compactCards = compactCards,
                                onTaskClick = { selectedTaskForDetailId = it.id },
                                onToggleStatus = handleToggleTaskStatus,
                                onEditTask = handleInitiateEditTask,
                                onDeleteTask = handleInitiateDeleteTask,
                                onNavigateToAddTask = {
                                    taskToEditId = null
                                    currentSection = StudyMateSection.ADD_TASK
                                }
                            )
                        }

                        StudyMateSection.ADD_TASK -> {
                            AddEditTaskScreen(
                                taskToEdit = taskToEdit,
                                onSaveTask = handleSaveOrUpdateTask,
                                onCancel = {
                                    val wasEditing = taskToEditId != null
                                    taskToEditId = null
                                    currentSection = if (wasEditing) {
                                        StudyMateSection.TASKS
                                    } else {
                                        StudyMateSection.HOME
                                    }
                                }
                            )
                        }

                        StudyMateSection.SETTINGS -> {
                            SettingsScreen(
                                studentName = studentName,
                                onStudentNameChange = { studentName = it },
                                darkTheme = darkTheme,
                                onDarkThemeChange = onDarkThemeChange,
                                compactCards = compactCards,
                                onCompactCardsChange = { compactCards = it },
                                totalTasksCount = tasks.size,
                                onResetSampleTasks = {
                                    tasks.clear()
                                    tasks.addAll(DateUtils.getInitialSampleTasks())
                                    showFeedback("Restored sample university tasks")
                                },
                                onClearAllTasks = {
                                    tasks.clear()
                                    showFeedback("Cleared all tasks from in-memory list")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
