/// Core Task model and enums for StudyMate (Flutter & Dart implementation).
enum TaskPriority {
  low('Low'),
  medium('Medium'),
  high('High');

  final String label;
  const TaskPriority(this.label);
}

enum TaskCategory {
  assignment('Assignment'),
  labReport('Lab Report'),
  quiz('Quiz'),
  examination('Examination'),
  presentation('Presentation'),
  project('Project'),
  other('Other');

  final String label;
  const TaskCategory(this.label);
}

enum TaskFilter {
  all('All Tasks'),
  pending('Pending'),
  completed('Completed');

  final String label;
  const TaskFilter(this.label);
}

enum TaskSortOrder {
  earliestFirst('Earliest Deadline'),
  latestFirst('Latest Deadline');

  final String label;
  const TaskSortOrder(this.label);
}

class Task {
  final String id;
  String title;
  String description;
  String subject;
  TaskCategory category;
  DateTime deadline;
  TaskPriority priority;
  bool isCompleted;
  final DateTime createdAt;

  Task({
    required this.id,
    required this.title,
    this.description = '',
    required this.subject,
    this.category = TaskCategory.assignment,
    required this.deadline,
    this.priority = TaskPriority.medium,
    this.isCompleted = false,
    DateTime? createdAt,
  }) : createdAt = createdAt ?? DateTime.now();

  String get statusLabel => isCompleted ? 'Completed' : 'Pending';

  Task copyWith({
    String? id,
    String? title,
    String? description,
    String? subject,
    TaskCategory? category,
    DateTime? deadline,
    TaskPriority? priority,
    bool? isCompleted,
    DateTime? createdAt,
  }) {
    return Task(
      id: id ?? this.id,
      title: title ?? this.title,
      description: description ?? this.description,
      subject: subject ?? this.subject,
      category: category ?? this.category,
      deadline: deadline ?? this.deadline,
      priority: priority ?? this.priority,
      isCompleted: isCompleted ?? this.isCompleted,
      createdAt: createdAt ?? this.createdAt,
    );
  }
}
