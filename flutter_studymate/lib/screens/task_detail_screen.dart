import 'package:flutter/material.dart';
import '../models/task.dart';
import '../utils/date_formatter.dart';

/// Complete Task Details Bottom Sheet / Screen for StudyMate (Flutter Material 3).
class TaskDetailSheet extends StatelessWidget {
  final Task task;
  final VoidCallback onToggleStatus;
  final VoidCallback onEditTask;
  final VoidCallback onDeleteTask;

  const TaskDetailSheet({
    super.key,
    required this.task,
    required this.onToggleStatus,
    required this.onEditTask,
    required this.onDeleteTask,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.fromLTRB(24, 20, 24, 32),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Chip(
                label: Text(task.priority.label),
                visualDensity: VisualDensity.compact,
              ),
              IconButton(
                onPressed: () => Navigator.pop(context),
                icon: const Icon(Icons.close),
              ),
            ],
          ),
          const SizedBox(height: 6),
          Text(
            task.title,
            style: theme.textTheme.headlineSmall?.copyWith(
              fontWeight: FontWeight.bold,
            ),
          ),
          const SizedBox(height: 6),
          Text(
            '${task.subject} • ${task.category.label}',
            style: theme.textTheme.titleSmall?.copyWith(
              color: theme.colorScheme.primary,
              fontWeight: FontWeight.w600,
            ),
          ),
          const Divider(height: 24),
          _InfoRow(label: 'Unique Task ID', value: task.id),
          const SizedBox(height: 8),
          _InfoRow(
            label: 'Deadline',
            value:
                '${DateFormatter.formatDate(task.deadline)} (${DateFormatter.getRelativeDeadline(task.deadline, task.isCompleted)})',
          ),
          const SizedBox(height: 8),
          _InfoRow(label: 'Status', value: task.statusLabel),
          const SizedBox(height: 16),
          Text(
            'Description & Study Notes',
            style: theme.textTheme.titleSmall?.copyWith(
              fontWeight: FontWeight.bold,
            ),
          ),
          const SizedBox(height: 6),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(14),
            decoration: BoxDecoration(
              color: theme.colorScheme.surfaceContainerHighest.withOpacity(0.5),
              borderRadius: BorderRadius.circular(12),
            ),
            child: Text(
              task.description.isEmpty
                  ? 'No additional description provided for this academic task.'
                  : task.description,
              style: theme.textTheme.bodyMedium,
            ),
          ),
          const SizedBox(height: 20),
          SizedBox(
            width: double.infinity,
            child: FilledButton.icon(
              onPressed: onToggleStatus,
              icon: Icon(
                task.isCompleted ? Icons.pending_actions : Icons.check_circle,
              ),
              label: Text(
                task.isCompleted ? 'Mark as Pending' : 'Mark as Completed',
              ),
            ),
          ),
          const SizedBox(height: 10),
          Row(
            children: [
              Expanded(
                child: OutlinedButton.icon(
                  onPressed: onEditTask,
                  icon: const Icon(Icons.edit_outlined, size: 18),
                  label: const Text('Edit Task'),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: OutlinedButton.icon(
                  onPressed: onDeleteTask,
                  icon: const Icon(
                    Icons.delete_outline,
                    size: 18,
                    color: Color(0xFFDC2626),
                  ),
                  label: const Text(
                    'Delete',
                    style: TextStyle(color: Color(0xFFDC2626)),
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _InfoRow extends StatelessWidget {
  final String label;
  final String value;

  const _InfoRow({required this.label, required this.value});

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text(label, style: const TextStyle(color: Colors.grey)),
        Text(value, style: const TextStyle(fontWeight: FontWeight.w600)),
      ],
    );
  }
}
