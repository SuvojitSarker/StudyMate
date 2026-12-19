package com.example.utils

import com.example.models.Task
import com.example.models.TaskCategory
import com.example.models.TaskPriority
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Utility object for formatting dates, calculating deadline urgency,
 * and generating initial in-memory sample university tasks.
 */
object DateUtils {

    /**
     * Formats the current date for the Home Dashboard header (e.g., "Friday, October 30, 2026").
     */
    fun getFormattedCurrentDate(): String {
        val formatter = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.US)
        return formatter.format(Date())
    }

    /**
     * Formats a deadline timestamp into a readable date string (e.g., "Nov 04, 2026").
     */
    fun formatDeadline(millis: Long): String {
        val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        return formatter.format(Date(millis))
    }

    /**
     * Formats a full timestamp for the Task Details screen.
     */
    fun formatDateTime(millis: Long): String {
        val formatter = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US)
        return formatter.format(Date(millis))
    }

    /**
     * Normalizes a timestamp to the start of the day (00:00:00) for accurate day comparisons.
     */
    fun normalizeToStartOfDay(millis: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    /**
     * Returns a human-readable relative deadline text (e.g., "Due Today", "Due in 3 days", "Overdue by 1 day").
     */
    fun getRelativeDeadlineLabel(deadlineMillis: Long, isCompleted: Boolean): String {
        if (isCompleted) return "Completed"
        val todayStart = normalizeToStartOfDay(System.currentTimeMillis())
        val deadlineStart = normalizeToStartOfDay(deadlineMillis)
        val diffMillis = deadlineStart - todayStart
        val diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis).toInt()

        return when {
            diffDays < -1 -> "Overdue by ${-diffDays} days"
            diffDays == -1 -> "Overdue by 1 day"
            diffDays == 0 -> "Due Today"
            diffDays == 1 -> "Due Tomorrow"
            else -> "Due in $diffDays days"
        }
    }

    /**
     * Returns true if the task is pending and its deadline is today or in the past.
     */
    fun isUrgentOrOverdue(deadlineMillis: Long, isCompleted: Boolean): Boolean {
        if (isCompleted) return false
        val todayStart = normalizeToStartOfDay(System.currentTimeMillis())
        val deadlineStart = normalizeToStartOfDay(deadlineMillis)
        val diffDays = TimeUnit.MILLISECONDS.toDays(deadlineStart - todayStart)
        return diffDays <= 1
    }

    /**
     * Helper to offset days from today for initial sample academic tasks.
     */
    private fun daysFromToday(days: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return normalizeToStartOfDay(calendar.timeInMillis)
    }

    /**
     * Provides realistic university CSE academic tasks for initial in-memory state.
     */
    fun getInitialSampleTasks(): List<Task> {
        val now = System.currentTimeMillis()
        return listOf(
            Task(
                id = "TASK-1001",
                title = "Final Software Engineering Project Presentation",
                description = "Prepare architecture slides, UML class diagrams, and live StudyMate demonstration for the viva panel.",
                subject = "CSE 3201 • Software Engineering",
                category = TaskCategory.PRESENTATION,
                deadlineMillis = daysFromToday(2),
                priority = TaskPriority.HIGH,
                isCompleted = false,
                createdAt = now - 600_000L
            ),
            Task(
                id = "TASK-1002",
                title = "AVL Tree & Red-Black Tree Balancing Lab Report",
                description = "Include complexity analysis tables, rotation dry-runs, and C++/Java source code outputs.",
                subject = "CSE 2102 • Data Structures Lab",
                category = TaskCategory.LAB_REPORT,
                deadlineMillis = daysFromToday(1),
                priority = TaskPriority.HIGH,
                isCompleted = false,
                createdAt = now - 1_800_000L
            ),
            Task(
                id = "TASK-1003",
                title = "SQL Normalization (1NF to BCNF) Assignment",
                description = "Solve the 5 university schema decomposition problems and verify dependency preservation.",
                subject = "CSE 3103 • Database Systems",
                category = TaskCategory.ASSIGNMENT,
                deadlineMillis = daysFromToday(5),
                priority = TaskPriority.MEDIUM,
                isCompleted = false,
                createdAt = now - 3_600_000L
            ),
            Task(
                id = "TASK-1004",
                title = "Midterm Examination: CPU Scheduling & Deadlocks",
                description = "Revise Round Robin, SJF, Banker's Algorithm, and semaphore synchronization problems.",
                subject = "CSE 3105 • Operating Systems",
                category = TaskCategory.EXAMINATION,
                deadlineMillis = daysFromToday(7),
                priority = TaskPriority.HIGH,
                isCompleted = false,
                createdAt = now - 7_200_000L
            ),
            Task(
                id = "TASK-1005",
                title = "Class Quiz #2 on Subnetting & CIDR Routing",
                description = "Practice IPv4 VLSM subnetting calculations and routing table lookup questions.",
                subject = "CSE 3207 • Computer Networks",
                category = TaskCategory.QUIZ,
                deadlineMillis = daysFromToday(-1),
                priority = TaskPriority.LOW,
                isCompleted = true,
                createdAt = now - 14_400_000L
            ),
            Task(
                id = "TASK-1006",
                title = "Mobile UI/UX Wireframe & Prototype Submission",
                description = "Submit clean Material 3 screen layouts, user flow diagram, and color token specification.",
                subject = "CSE 3202 • Software Dev Project",
                category = TaskCategory.PROJECT,
                deadlineMillis = daysFromToday(-2),
                priority = TaskPriority.MEDIUM,
                isCompleted = true,
                createdAt = now - 28_800_000L
            )
        )
    }
}
