import 'package:flutter/material.dart';
import '../models/task.dart';
import '../widgets/task_card.dart';

/// Dedicated Task List Screen with Search, Filter (All/Pending/Completed),
/// and Sort (Earliest/Latest Deadline) using Flutter setState().
class TaskListScreen extends StatefulWidget {
  final List<Task> tasks;
  final ValueChanged<Task> onTaskTap;
  final ValueChanged<Task> onToggleStatus;
  final ValueChanged<Task> onEditTask;
  final ValueChanged<Task> onDeleteTask;

  const TaskListScreen({
    super.key,
    required this.tasks,
    required this.onTaskTap,
    required this.onToggleStatus,
    required this.onEditTask,
    required this.onDeleteTask,
  });

  @override
  State<TaskListScreen> createState() => _TaskListScreenState();
}

class _TaskListScreenState extends State<TaskListScreen> {
  String _searchQuery = '';
  TaskFilter _selectedFilter = TaskFilter.all;
  TaskSortOrder _sortOrder = TaskSortOrder.earliestFirst;

  @override
  Widget build(BuildContext context) {
    final displayedTasks = widget.tasks.where((task) {
      final matchesSearch = _searchQuery.trim().isEmpty ||
          task.title.toLowerCase().contains(_searchQuery.trim().toLowerCase());
      final matchesFilter = switch (_selectedFilter) {
        TaskFilter.all => true,
        TaskFilter.pending => !task.isCompleted,
        TaskFilter.completed => task.isCompleted,
      };
      return matchesSearch && matchesFilter;
    }).toList()
      ..sort((a, b) {
        return _sortOrder == TaskSortOrder.earliestFirst
            ? a.deadline.compareTo(b.deadline)
            : b.deadline.compareTo(a.deadline);
      });

    return Padding(
      padding: const EdgeInsets.all(18),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                'Academic Tasks (${displayedTasks.length})',
                style: Theme.of(context)
                    .textTheme
                    .headlineSmall
                    ?.copyWith(fontWeight: FontWeight.bold),
              ),
              ActionChip(
                avatar: const Icon(Icons.swap_vert, size: 18),
                label: Text(_sortOrder.label),
                onPressed: () {
                  setState(() {
                    _sortOrder = _sortOrder == TaskSortOrder.earliestFirst
                        ? TaskSortOrder.latestFirst
                        : TaskSortOrder.earliestFirst;
                  });
                },
              ),
            ],
          ),
          const SizedBox(height: 12),
          TextField(
            onChanged: (value) => setState(() => _searchQuery = value),
            decoration: InputDecoration(
              hintText: 'Search tasks by title...',
              prefixIcon: const Icon(Icons.search),
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(14),
              ),
            ),
          ),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            children: TaskFilter.values.map((filter) {
              return ChoiceChip(
                label: Text(filter.label),
                selected: _selectedFilter == filter,
                onSelected: (_) => setState(() => _selectedFilter = filter),
              );
            }).toList(),
          ),
          const SizedBox(height: 12),
          Expanded(
            child: displayedTasks.isEmpty
                ? const Center(
                    child: Text('No tasks match the current search and filter.'),
                  )
                : ListView.builder(
                    itemCount: displayedTasks.length,
                    itemBuilder: (context, index) {
                      final task = displayedTasks[index];
                      return TaskCard(
                        task: task,
                        onTap: () => widget.onTaskTap(task),
                        onToggleStatus: () => widget.onToggleStatus(task),
                        onEdit: () => widget.onEditTask(task),
                        onDelete: () => widget.onDeleteTask(task),
                      );
                    },
                  ),
          ),
        ],
      ),
    );
  }
}
