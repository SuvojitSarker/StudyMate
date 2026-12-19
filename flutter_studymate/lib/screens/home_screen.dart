import 'package:flutter/material.dart';
import '../models/task.dart';
import '../utils/date_formatter.dart';
import '../widgets/task_card.dart';

/// Home Dashboard Screen for StudyMate (Flutter Material 3).
class HomeScreen extends StatelessWidget {
  final List<Task> tasks;
  final String studentName;
  final ValueChanged<Task> onTaskTap;
  final ValueChanged<Task> onToggleStatus;
  final ValueChanged<Task> onEditTask;
  final ValueChanged<Task> onDeleteTask;
  final VoidCallback onSeeAllTasks;
  final VoidCallback onAddNewTask;

  const HomeScreen({
    super.key,
    required this.tasks,
    required this.studentName,
    required this.onTaskTap,
    required this.onToggleStatus,
    required this.onEditTask,
    required this.onDeleteTask,
    required this.onSeeAllTasks,
    required this.onAddNewTask,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final totalTasks = tasks.length;
    final completedTasks = tasks.where((t) => t.isCompleted).length;
    final pendingTasks = tasks.where((t) => !t.isCompleted).length;

    final upcomingTasks = tasks.where((t) => !t.isCompleted).toList()
      ..sort((a, b) => a.deadline.compareTo(b.deadline));

    final recentTasks = List<Task>.from(tasks)
      ..sort((a, b) => b.createdAt.compareTo(a.createdAt));

    return ListView(
      padding: const EdgeInsets.all(18),
      children: [
        Text(
          DateFormatter.formatFullToday().toUpperCase(),
          style: theme.textTheme.labelMedium?.copyWith(
            color: theme.colorScheme.primary,
            fontWeight: FontWeight.bold,
          ),
        ),
        const SizedBox(height: 4),
        Text(
          'Welcome, $studentName 👋',
          style: theme.textTheme.headlineSmall?.copyWith(
            fontWeight: FontWeight.bold,
          ),
        ),
        const SizedBox(height: 4),
        Text(
          'Organize and track your university academic tasks.',
          style: theme.textTheme.bodyMedium,
        ),
        const SizedBox(height: 16),

        // In-Memory Notice Banner
        Container(
          padding: const EdgeInsets.all(12),
          decoration: BoxDecoration(
            color: const Color(0xFFDBEAFE),
            borderRadius: BorderRadius.circular(14),
          ),
          child: const Row(
            children: [
              Icon(Icons.info_outline, color: Color(0xFF1E3A8A)),
              SizedBox(width: 10),
              Expanded(
                child: Text(
                  'Stage 1 In-Memory Mode: All tasks are stored in an in-memory List<Task> and reset when the app restarts.',
                  style: TextStyle(fontSize: 12, color: Color(0xFF1E3A8A)),
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 16),

        // Automatic Dashboard Statistics Row
        Row(
          children: [
            Expanded(
              child: _StatBox(
                label: 'Total Tasks',
                count: totalTasks,
                color: const Color(0xFF1E3A8A),
                icon: Icons.assignment_outlined,
              ),
            ),
            const SizedBox(width: 10),
            Expanded(
              child: _StatBox(
                label: 'Pending',
                count: pendingTasks,
                color: const Color(0xFFD97706),
                icon: Icons.pending_actions_outlined,
              ),
            ),
            const SizedBox(width: 10),
            Expanded(
              child: _StatBox(
                label: 'Completed',
                count: completedTasks,
                color: const Color(0xFF15803D),
                icon: Icons.check_circle_outline,
              ),
            ),
          ],
        ),
        const SizedBox(height: 24),

        // Upcoming Deadlines Section
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(
              'Upcoming Deadlines',
              style: theme.textTheme.titleLarge
                  ?.copyWith(fontWeight: FontWeight.bold),
            ),
            TextButton(
              onPressed: onSeeAllTasks,
              child: const Text('See All'),
            ),
          ],
        ),
        const SizedBox(height: 8),
        if (upcomingTasks.isEmpty)
          const Card(
            child: Padding(
              padding: EdgeInsets.all(20),
              child: Text('No pending deadlines! All coursework is up to date.'),
            ),
          )
        else
          ...upcomingTasks.take(3).map(
                (task) => TaskCard(
              task: task,
              onTap: () => onTaskTap(task),
              onToggleStatus: () => onToggleStatus(task),
              onEdit: () => onEditTask(task),
              onDelete: () => onDeleteTask(task),
            ),
          ),

        const SizedBox(height: 16),

        // Recently Created Tasks Section
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(
              'Recently Created Tasks',
              style: theme.textTheme.titleLarge
                  ?.copyWith(fontWeight: FontWeight.bold),
            ),
            TextButton(
              onPressed: onSeeAllTasks,
              child: const Text('See All'),
            ),
          ],
        ),
        const SizedBox(height: 8),
        if (recentTasks.isEmpty)
          const Card(
            child: Padding(
              padding: EdgeInsets.all(20),
              child: Text('Your task list is currently empty.'),
            ),
          )
        else
          ...recentTasks.take(3).map(
                (task) => TaskCard(
              task: task,
              onTap: () => onTaskTap(task),
              onToggleStatus: () => onToggleStatus(task),
              onEdit: () => onEditTask(task),
              onDelete: () => onDeleteTask(task),
            ),
          ),
      ],
    );
  }
}

class _StatBox extends StatelessWidget {
  final String label;
  final int count;
  final Color color;
  final IconData icon;

  const _StatBox({
    required this.label,
    required this.count,
    required this.color,
    required this.icon,
  });

  @override
  Widget build(BuildContext context) {
    return Card(
      elevation: 1.5,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon, color: color, size: 22),
            const SizedBox(height: 8),
            Text(
              '$count',
              style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
            ),
            Text(label, style: const TextStyle(fontSize: 12)),
          ],
        ),
      ),
    );
  }
}
