import 'package:flutter/material.dart';
import 'models/task.dart';
import 'screens/add_edit_task_screen.dart';
import 'screens/home_screen.dart';
import 'screens/settings_screen.dart';
import 'screens/task_detail_screen.dart';
import 'screens/task_list_screen.dart';
import 'utils/date_formatter.dart';

void main() {
  runApp(const StudyMateFlutterApp());
}

class StudyMateFlutterApp extends StatefulWidget {
  const StudyMateFlutterApp({super.key});

  @override
  State<StudyMateFlutterApp> createState() => _StudyMateFlutterAppState();
}

class _StudyMateFlutterAppState extends State<StudyMateFlutterApp> {
  final List<Task> _tasks = DateFormatter.getInitialSampleTasks();
  int _selectedIndex = 0;
  Task? _taskToEdit;
  String _studentName = 'CSE Student';
  bool _darkMode = false;

  void _saveTask(Task task) {
    setState(() {
      final index = _tasks.indexWhere((t) => t.id == task.id);
      if (index >= 0) {
        _tasks[index] = task;
      } else {
        _tasks.insert(0, task);
      }
      _taskToEdit = null;
      _selectedIndex = 1;
    });
  }

  void _toggleTaskStatus(Task task) {
    setState(() {
      task.isCompleted = !task.isCompleted;
    });
  }

  Future<void> _confirmDeleteTask(BuildContext context, Task task) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Delete Academic Task?'),
        content: Text('Are you sure you want to delete "${task.title}"?'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx, false),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(ctx, true),
            child: const Text('Delete'),
          ),
        ],
      ),
    );
    if (confirmed == true) {
      setState(() {
        _tasks.removeWhere((t) => t.id == task.id);
      });
    }
  }

  void _showTaskDetails(BuildContext context, Task task) {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      builder: (ctx) => TaskDetailSheet(
        task: task,
        onToggleStatus: () {
          Navigator.pop(ctx);
          _toggleTaskStatus(task);
        },
        onEditTask: () {
          Navigator.pop(ctx);
          setState(() {
            _taskToEdit = task;
            _selectedIndex = 2;
          });
        },
        onDeleteTask: () {
          Navigator.pop(ctx);
          _confirmDeleteTask(context, task);
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'StudyMate',
      debugShowCheckedModeBanner: false,
      themeMode: _darkMode ? ThemeMode.dark : ThemeMode.light,
      theme: ThemeData(
        useMaterial3: true,
        colorSchemeSeed: const Color(0xFF1E3A8A),
        scaffoldBackgroundColor: const Color(0xFFF8FAFC),
      ),
      darkTheme: ThemeData(
        useMaterial3: true,
        brightness: Brightness.dark,
        colorSchemeSeed: const Color(0xFF1E3A8A),
      ),
      home: Builder(
        builder: (innerContext) => Scaffold(
          body: SafeArea(
            child: IndexedStack(
              index: _selectedIndex,
              children: [
                HomeScreen(
                  tasks: _tasks,
                  studentName: _studentName.isEmpty ? 'Student' : _studentName,
                  onTaskTap: (t) => _showTaskDetails(innerContext, t),
                  onToggleStatus: _toggleTaskStatus,
                  onEditTask: (t) => setState(() {
                    _taskToEdit = t;
                    _selectedIndex = 2;
                  }),
                  onDeleteTask: (t) => _confirmDeleteTask(innerContext, t),
                  onSeeAllTasks: () => setState(() => _selectedIndex = 1),
                  onAddNewTask: () => setState(() {
                    _taskToEdit = null;
                    _selectedIndex = 2;
                  }),
                ),
                TaskListScreen(
                  tasks: _tasks,
                  onTaskTap: (t) => _showTaskDetails(innerContext, t),
                  onToggleStatus: _toggleTaskStatus,
                  onEditTask: (t) => setState(() {
                    _taskToEdit = t;
                    _selectedIndex = 2;
                  }),
                  onDeleteTask: (t) => _confirmDeleteTask(innerContext, t),
                ),
                AddEditTaskScreen(
                  taskToEdit: _taskToEdit,
                  onSaveTask: _saveTask,
                  onCancel: () => setState(() {
                    _taskToEdit = null;
                    _selectedIndex = 0;
                  }),
                ),
                SettingsScreen(
                  studentName: _studentName,
                  onStudentNameChanged: (val) =>
                      setState(() => _studentName = val),
                  darkMode: _darkMode,
                  onDarkModeChanged: (val) => setState(() => _darkMode = val),
                  totalTasksCount: _tasks.length,
                  onResetSampleTasks: () => setState(() {
                    _tasks
                      ..clear()
                      ..addAll(DateFormatter.getInitialSampleTasks());
                  }),
                  onClearAllTasks: () => setState(() => _tasks.clear()),
                ),
              ],
            ),
          ),
          bottomNavigationBar: NavigationBar(
            selectedIndex: _selectedIndex,
            onDestinationSelected: (idx) => setState(() {
              if (idx != 2) _taskToEdit = null;
              _selectedIndex = idx;
            }),
            destinations: const [
              NavigationDestination(
                icon: Icon(Icons.home_outlined),
                selectedIcon: Icon(Icons.home),
                label: 'Home',
              ),
              NavigationDestination(
                icon: Icon(Icons.checklist_outlined),
                selectedIcon: Icon(Icons.checklist),
                label: 'Tasks',
              ),
              NavigationDestination(
                icon: Icon(Icons.add_circle_outline),
                selectedIcon: Icon(Icons.add_circle),
                label: 'Add Task',
              ),
              NavigationDestination(
                icon: Icon(Icons.settings_outlined),
                selectedIcon: Icon(Icons.settings),
                label: 'Settings',
              ),
            ],
          ),
        ),
      ),
    );
  }
}
