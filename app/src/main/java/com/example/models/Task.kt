package com.example.models

import java.util.UUID

/**
 * Priority levels for an academic task.
 */
enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

/**
 * Academic activity types to help university students categorize their coursework.
 */
enum class TaskCategory(val label: String) {
    ASSIGNMENT("Assignment"),
    LAB_REPORT("Lab Report"),
    QUIZ("Quiz"),
    EXAMINATION("Examination"),
    PRESENTATION("Presentation"),
    PROJECT("Project"),
    OTHER("Other")
}

/**
 * Filter options for the Task List screen.
 */
enum class TaskFilter(val label: String) {
    ALL("All Tasks"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

/**
 * Sort options for organizing tasks by deadline.
 */
enum class TaskSortOrder(val label: String) {
    EARLIEST_FIRST("Earliest Deadline"),
    LATEST_FIRST("Latest Deadline")
}

/**
 * Core Task model class representing a single academic activity in StudyMate.
 * Every task has a unique [id] generated automatically by default.
 */
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val subject: String,
    val category: TaskCategory = TaskCategory.ASSIGNMENT,
    val deadlineMillis: Long,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val statusLabel: String
        get() = if (isCompleted) "Completed" else "Pending"
}
