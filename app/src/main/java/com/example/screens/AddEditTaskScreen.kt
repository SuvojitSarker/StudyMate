package com.example.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.models.Task
import com.example.models.TaskCategory
import com.example.models.TaskPriority
import com.example.ui.theme.PriorityHighBg
import com.example.ui.theme.PriorityHighBorder
import com.example.ui.theme.PriorityHighText
import com.example.ui.theme.PriorityLowBg
import com.example.ui.theme.PriorityLowBorder
import com.example.ui.theme.PriorityLowText
import com.example.ui.theme.PriorityMediumBg
import com.example.ui.theme.PriorityMediumBorder
import com.example.ui.theme.PriorityMediumText
import com.example.utils.DateUtils
import java.util.UUID

/**
 * Add & Edit Task Screen for StudyMate.
 * Validates required fields:
 * - Task Title (Required)
 * - Subject Name (Required)
 * - Deadline Date (Required)
 * - Priority Level: Low, Medium, or High
 * - Description (Optional)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTaskScreen(
    taskToEdit: Task?,
    onSaveTask: (Task) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = taskToEdit != null

    var title by rememberSaveable(taskToEdit?.id) {
        mutableStateOf(taskToEdit?.title ?: "")
    }
    var subject by rememberSaveable(taskToEdit?.id) {
        mutableStateOf(taskToEdit?.subject ?: "")
    }
    var description by rememberSaveable(taskToEdit?.id) {
        mutableStateOf(taskToEdit?.description ?: "")
    }
    var selectedCategory by rememberSaveable(taskToEdit?.id) {
        mutableStateOf(taskToEdit?.category ?: TaskCategory.ASSIGNMENT)
    }
    var selectedPriority by rememberSaveable(taskToEdit?.id) {
        mutableStateOf(taskToEdit?.priority ?: TaskPriority.MEDIUM)
    }
    var selectedDeadlineMillis by rememberSaveable(taskToEdit?.id) {
        mutableStateOf<Long?>(taskToEdit?.deadlineMillis)
    }
    var isCompleted by rememberSaveable(taskToEdit?.id) {
        mutableStateOf(taskToEdit?.isCompleted ?: false)
    }

    // Validation error states
    var titleError by rememberSaveable { mutableStateOf<String?>(null) }
    var subjectError by rememberSaveable { mutableStateOf<String?>(null) }
    var deadlineError by rememberSaveable { mutableStateOf<String?>(null) }

    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    // Reset validation errors if switching between Add and Edit modes
    LaunchedEffect(taskToEdit?.id) {
        titleError = null
        subjectError = null
        deadlineError = null
    }

    if (isEditing) {
        BackHandler {
            onCancel()
        }
    }

    val suggestedSubjects = remember {
        listOf(
            "CSE 3201 • Software Engineering",
            "CSE 2102 • Data Structures",
            "CSE 3103 • Database Systems",
            "CSE 3105 • Operating Systems",
            "CSE 3207 • Computer Networks",
            "MAT 2101 • Linear Algebra"
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDeadlineMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { pickedMillis ->
                            selectedDeadlineMillis = DateUtils.normalizeToStartOfDay(pickedMillis)
                            deadlineError = null
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("confirm_date_picker_button")
                ) {
                    Text("Select Date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("add_edit_task_form"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Form Header
            Column {
                Text(
                    text = if (isEditing) "Edit Academic Task" else "Create Academic Task",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isEditing) {
                        "Update task details, deadline, priority, or completion status."
                    } else {
                        "Fields marked with * are required to schedule your task."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Main Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Task Title (Required)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Task Title *",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                if (it.isNotBlank()) titleError = null
                            },
                            placeholder = {
                                Text("e.g., Final Software Engineering Presentation")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Title,
                                    contentDescription = "Task Title"
                                )
                            },
                            isError = titleError != null,
                            supportingText = titleError?.let { err ->
                                {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(err)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_task_title")
                        )
                    }

                    // 2. Subject Name (Required) + Quick Course Suggestions
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Subject Name *",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = subject,
                            onValueChange = {
                                subject = it
                                if (it.isNotBlank()) subjectError = null
                            },
                            placeholder = {
                                Text("e.g., CSE 3201 • Software Engineering")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.School,
                                    contentDescription = "Subject Name"
                                )
                            },
                            isError = subjectError != null,
                            supportingText = subjectError?.let { err ->
                                {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(err)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_subject_name")
                        )

                        Text(
                            text = "Quick Select University Course:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            suggestedSubjects.forEach { course ->
                                FilterChip(
                                    selected = subject == course,
                                    onClick = {
                                        subject = course
                                        subjectError = null
                                    },
                                    label = {
                                        Text(
                                            text = course,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }

                    // 3. Academic Task Category
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Category,
                                contentDescription = "Category",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Academic Activity Type",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TaskCategory.entries.forEach { category ->
                                val selected = selectedCategory == category
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category.label) },
                                    leadingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }

                    // 4. Deadline Date Picker (Required)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Deadline Date *",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showDatePicker = true }
                                .testTag("select_deadline_button"),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (deadlineError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = "Pick deadline date",
                                        tint = if (deadlineError != null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        }
                                    )
                                    Column {
                                        Text(
                                            text = selectedDeadlineMillis?.let {
                                                DateUtils.formatDeadline(it)
                                            } ?: "Tap to select deadline date",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = if (selectedDeadlineMillis != null) {
                                                    FontWeight.SemiBold
                                                } else {
                                                    FontWeight.Normal
                                                }
                                            ),
                                            color = if (selectedDeadlineMillis != null) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        selectedDeadlineMillis?.let { millis ->
                                            Text(
                                                text = DateUtils.getRelativeDeadlineLabel(millis, false),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Quick date shortcut buttons (Today, Tomorrow, +3 Days, +7 Days)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Today" to 0,
                                "Tomorrow" to 1,
                                "In 3 Days" to 3,
                                "Next Week" to 7
                            ).forEach { (label, daysOffset) ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        val cal = java.util.Calendar.getInstance()
                                        cal.add(java.util.Calendar.DAY_OF_YEAR, daysOffset)
                                        selectedDeadlineMillis = DateUtils.normalizeToStartOfDay(cal.timeInMillis)
                                        deadlineError = null
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag("quick_date_${label.lowercase().replace(" ", "_")}")
                                )
                            }
                        }

                        if (deadlineError != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(start = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = deadlineError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    // 5. Priority Level Selector (Low, Medium, High)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Flag,
                                contentDescription = "Priority Level",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Priority Level *",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TaskPriority.entries.forEach { priority ->
                                val isSelected = selectedPriority == priority
                                val (bgColor, textColor, borderColor) = when (priority) {
                                    TaskPriority.LOW -> Triple(PriorityLowBg, PriorityLowText, PriorityLowBorder)
                                    TaskPriority.MEDIUM -> Triple(PriorityMediumBg, PriorityMediumText, PriorityMediumBorder)
                                    TaskPriority.HIGH -> Triple(PriorityHighBg, PriorityHighText, PriorityHighBorder)
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedPriority = priority }
                                        .testTag("priority_option_${priority.name.lowercase()}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) bgColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) textColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(textColor)
                                        )
                                        Text(
                                            text = priority.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) textColor else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6. Optional Task Status Switch (shown when editing an existing task)
                    if (isEditing) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Task Completion Status",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isCompleted) "Currently marked as Completed" else "Currently marked as Pending",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = isCompleted,
                                    onCheckedChange = { isCompleted = it },
                                    modifier = Modifier.testTag("edit_status_switch")
                                )
                            }
                        }
                    }

                    // 7. Description (Optional)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Description (Optional)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = {
                                Text("Add chapter references, lab submission guidelines, or study notes...")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = "Description"
                                )
                            },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_task_description")
                        )
                    }
                }
            }

            // Form Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        // Reset fields or cancel edit
                        title = ""
                        subject = ""
                        description = ""
                        selectedDeadlineMillis = null
                        titleError = null
                        subjectError = null
                        deadlineError = null
                        onCancel()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cancel_task_form_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isEditing) "Cancel Edit" else "Cancel")
                }

                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        val trimmedSubject = subject.trim()
                        val trimmedDescription = description.trim()

                        var isValid = true
                        if (trimmedTitle.isEmpty()) {
                            titleError = "Task title is required"
                            isValid = false
                        }
                        if (trimmedSubject.isEmpty()) {
                            subjectError = "Subject name is required"
                            isValid = false
                        }
                        if (selectedDeadlineMillis == null) {
                            deadlineError = "Please select a deadline date"
                            isValid = false
                        }

                        if (isValid && selectedDeadlineMillis != null) {
                            val savedTask = Task(
                                id = taskToEdit?.id ?: "TASK-${UUID.randomUUID().toString().take(8).uppercase()}",
                                title = trimmedTitle,
                                description = trimmedDescription,
                                subject = trimmedSubject,
                                category = selectedCategory,
                                deadlineMillis = selectedDeadlineMillis!!,
                                priority = selectedPriority,
                                isCompleted = isCompleted,
                                createdAt = taskToEdit?.createdAt ?: System.currentTimeMillis()
                            )
                            onSaveTask(savedTask)
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("save_task_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isEditing) "Update Task" else "Save Task",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
