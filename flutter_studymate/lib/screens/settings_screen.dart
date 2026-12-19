import 'package:flutter/material.dart';

/// Settings Screen for StudyMate (Flutter Material 3).
class SettingsScreen extends StatelessWidget {
  final String studentName;
  final ValueChanged<String> onStudentNameChanged;
  final bool darkMode;
  final ValueChanged<bool> onDarkModeChanged;
  final int totalTasksCount;
  final VoidCallback onResetSampleTasks;
  final VoidCallback onClearAllTasks;

  const SettingsScreen({
    super.key,
    required this.studentName,
    required this.onStudentNameChanged,
    required this.darkMode,
    required this.onDarkModeChanged,
    required this.totalTasksCount,
    required this.onResetSampleTasks,
    required this.onClearAllTasks,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return ListView(
      padding: const EdgeInsets.all(18),
      children: [
        Text(
          'Settings & Info',
          style: theme.textTheme.headlineSmall?.copyWith(
            fontWeight: FontWeight.bold,
          ),
        ),
        const SizedBox(height: 4),
        const Text('Customize preferences and review application details.'),
        const SizedBox(height: 16),
        Card(
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Preferences',
                  style: theme.textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(height: 12),
                TextFormField(
                  initialValue: studentName,
                  decoration: const InputDecoration(
                    labelText: 'Dashboard Greeting Name',
                    border: OutlineInputBorder(),
                  ),
                  onChanged: onStudentNameChanged,
                ),
                const SizedBox(height: 8),
                SwitchListTile(
                  contentPadding: EdgeInsets.zero,
                  title: const Text('Dark Mode'),
                  subtitle: const Text('Switch between Light Grey and Dark Indigo'),
                  value: darkMode,
                  onChanged: onDarkModeChanged,
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 16),
        Card(
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'In-Memory Data Management (Stage 1)',
                  style: theme.textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(height: 8),
                const Text(
                  'All tasks are stored in an in-memory List<Task> without external databases. Tasks will be lost when the application process restarts.',
                  style: TextStyle(fontSize: 13),
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: OutlinedButton(
                        onPressed: onResetSampleTasks,
                        child: const Text('Reset Sample Data'),
                      ),
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: OutlinedButton(
                        onPressed: totalTasksCount > 0 ? onClearAllTasks : null,
                        child: Text('Clear All ($totalTasksCount)'),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 16),
        Card(
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
          child: const ListTile(
            leading: Icon(Icons.school_outlined),
            title: Text('StudyMate v1.0.0'),
            subtitle: Text(
              'Student Task & Study Planner • University Software Development Project',
            ),
          ),
        ),
      ],
    );
  }
}
