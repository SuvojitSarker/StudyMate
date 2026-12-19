import '../models/task.dart';

/// Date formatting and sample task helper functions without external packages.
class DateFormatter {
  static const List<String> _months = [
    'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun',
    'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'
  ];

  static const List<String> _fullMonths = [
    'January', 'February', 'March', 'April', 'May', 'June',
    'July', 'August', 'September', 'October', 'November', 'December'
  ];

  static const List<String> _weekdays = [
    'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'
  ];

  static String formatFullToday() {
    final now = DateTime.now();
    final weekday = _weekdays[now.weekday - 1];
    final month = _fullMonths[now.month - 1];
    return '$weekday, $month ${now.day}, ${now.year}';
  }

  static String formatDate(DateTime date) {
    final month = _months[date.month - 1];
    final day = date.day.toString().padLeft(2, '0');
    return '$month $day, ${date.year}';
  }

  static String getRelativeDeadline(DateTime deadline, bool isCompleted) {
    if (isCompleted) return 'Completed';
    final now = DateTime.now();
    final today = DateTime(now.year, now.month, now.day);
    final target = DateTime(deadline.year, deadline.month, deadline.day);
    final diffDays = target.difference(today).inDays;

    if (diffDays < -1) return 'Overdue by ${-diffDays} days';
    if (diffDays == -1) return 'Overdue by 1 day';
    if (diffDays == 0) return 'Due Today';
    if (diffDays == 1) return 'Due Tomorrow';
    return 'Due in $diffDays days';
  }

  static List<Task> getInitialSampleTasks() {
    final now = DateTime.now();
    return [
      Task(
        id: 'TASK-1001',
        title: 'Final Software Engineering Project Presentation',
        description:
            'Prepare architecture slides, UML class diagrams, and live StudyMate demonstration for the viva panel.',
        subject: 'CSE 3201 • Software Engineering',
        category: TaskCategory.presentation,
        deadline: now.add(const Duration(days: 2)),
        priority: TaskPriority.high,
        isCompleted: false,
        createdAt: now.subtract(const Duration(minutes: 10)),
      ),
      Task(
        id: 'TASK-1002',
        title: 'AVL Tree & Red-Black Tree Balancing Lab Report',
        description:
            'Include complexity analysis tables, rotation dry-runs, and source code outputs.',
        subject: 'CSE 2102 • Data Structures Lab',
        category: TaskCategory.labReport,
        deadline: now.add(const Duration(days: 1)),
        priority: TaskPriority.high,
        isCompleted: false,
        createdAt: now.subtract(const Duration(minutes: 30)),
      ),
      Task(
        id: 'TASK-1003',
        title: 'SQL Normalization (1NF to BCNF) Assignment',
        description:
            'Solve the 5 university schema decomposition problems and verify dependency preservation.',
        subject: 'CSE 3103 • Database Systems',
        category: TaskCategory.assignment,
        deadline: now.add(const Duration(days: 5)),
        priority: TaskPriority.medium,
        isCompleted: false,
        createdAt: now.subtract(const Duration(hours: 1)),
      ),
      Task(
        id: 'TASK-1004',
        title: 'Midterm Examination: CPU Scheduling & Deadlocks',
        description:
            'Revise Round Robin, SJF, Banker\'s Algorithm, and semaphore synchronization problems.',
        subject: 'CSE 3105 • Operating Systems',
        category: TaskCategory.examination,
        deadline: now.add(const Duration(days: 7)),
        priority: TaskPriority.high,
        isCompleted: false,
        createdAt: now.subtract(const Duration(hours: 2)),
      ),
      Task(
        id: 'TASK-1005',
        title: 'Class Quiz #2 on Subnetting & CIDR Routing',
        description:
            'Practice IPv4 VLSM subnetting calculations and routing table lookup questions.',
        subject: 'CSE 3207 • Computer Networks',
        category: TaskCategory.quiz,
        deadline: now.subtract(const Duration(days: 1)),
        priority: TaskPriority.low,
        isCompleted: true,
        createdAt: now.subtract(const Duration(hours: 4)),
      ),
    ];
  }
}
