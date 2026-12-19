import 'package:flutter/material.dart';
import '../models/task.dart';
import '../utils/date_formatter.dart';

/// Add & Edit Task Form Screen in Flutter with validation and date picker.
class AddEditTaskScreen extends StatefulWidget {
  final Task? taskToEdit;
  final ValueChanged<Task> onSaveTask;
  final VoidCallback onCancel;

  const AddEditTaskScreen({
    super.key,
    this.taskToEdit,
    required this.onSaveTask,
    required this.onCancel,
  });

  @override
  State<AddEditTaskScreen> createState() => _AddEditTaskScreenState();
}

class _AddEditTaskScreenState extends State<AddEditTaskScreen> {
  final _formKey = GlobalKey<FormState>();
  late TextEditingController _titleController;
  late TextEditingController _subjectController;
  late TextEditingController _descriptionController;
  DateTime? _selectedDeadline;
  TaskPriority _selectedPriority = TaskPriority.medium;
  TaskCategory _selectedCategory = TaskCategory.assignment;
  String? _deadlineError;

  @override
  void initState() {
    super.initState();
    _initFields();
  }

  @override
  void didUpdateWidget(covariant AddEditTaskScreen oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.taskToEdit?.id != widget.taskToEdit?.id) {
      _initFields();
    }
  }

  void _initFields() {
    final t = widget.taskToEdit;
    _titleController = TextEditingController(text: t?.title ?? '');
    _subjectController = TextEditingController(text: t?.subject ?? '');
    _descriptionController = TextEditingController(text: t?.description ?? '');
    _selectedDeadline = t?.deadline;
    _selectedPriority = t?.priority ?? TaskPriority.medium;
    _selectedCategory = t?.category ?? TaskCategory.assignment;
    _deadlineError = null;
  }

  Future<void> _pickDeadline() async {
    final now = DateTime.now();
    final picked = await showDatePicker(
      context: context,
      initialDate: _selectedDeadline ?? now,
      firstDate: DateTime(now.year - 1),
      lastDate: DateTime(now.year + 5),
    );
    if (picked != null) {
      setState(() {
        _selectedDeadline = picked;
        _deadlineError = null;
      });
    }
  }

  void _submit() {
    final validForm = _formKey.currentState?.validate() ?? false;
    if (_selectedDeadline == null) {
      setState(() => _deadlineError = 'Please select a deadline date');
      return;
    }
    if (!validForm) return;

    final existing = widget.taskToEdit;
    final task = Task(
      id: existing?.id ?? 'TASK-${DateTime.now().millisecondsSinceEpoch}',
      title: _titleController.text.trim(),
      subject: _subjectController.text.trim(),
      description: _descriptionController.text.trim(),
      category: _selectedCategory,
      deadline: _selectedDeadline!,
      priority: _selectedPriority,
      isCompleted: existing?.isCompleted ?? false,
      createdAt: existing?.createdAt,
    );
    widget.onSaveTask(task);
  }

  @override
  Widget build(BuildContext context) {
    final isEditing = widget.taskToEdit != null;
    return SingleChildScrollView(
      padding: const EdgeInsets.all(18),
      child: Form(
        key: _formKey,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              isEditing ? 'Edit Academic Task' : 'Create Academic Task',
              style: Theme.of(context)
                  .textTheme
                  .headlineSmall
                  ?.copyWith(fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 16),
            TextFormField(
              controller: _titleController,
              decoration: const InputDecoration(
                labelText: 'Task Title *',
                border: OutlineInputBorder(),
              ),
              validator: (val) => (val == null || val.trim().isEmpty)
                  ? 'Task title is required'
                  : null,
            ),
            const SizedBox(height: 14),
            TextFormField(
              controller: _subjectController,
              decoration: const InputDecoration(
                labelText: 'Subject Name *',
                border: OutlineInputBorder(),
              ),
              validator: (val) => (val == null || val.trim().isEmpty)
                  ? 'Subject name is required'
                  : null,
            ),
            const SizedBox(height: 14),
            InkWell(
              onTap: _pickDeadline,
              child: InputDecorator(
                decoration: InputDecoration(
                  labelText: 'Deadline Date *',
                  errorText: _deadlineError,
                  border: const OutlineInputBorder(),
                ),
                child: Text(
                  _selectedDeadline != null
                      ? DateFormatter.formatDate(_selectedDeadline!)
                      : 'Tap to select deadline date',
                ),
              ),
            ),
            const SizedBox(height: 14),
            DropdownButtonFormField<TaskPriority>(
              value: _selectedPriority,
              decoration: const InputDecoration(
                labelText: 'Priority Level *',
                border: OutlineInputBorder(),
              ),
              items: TaskPriority.values
                  .map((p) => DropdownMenuItem(value: p, child: Text(p.label)))
                  .toList(),
              onChanged: (val) {
                if (val != null) setState(() => _selectedPriority = val);
              },
            ),
            const SizedBox(height: 14),
            TextFormField(
              controller: _descriptionController,
              maxLines: 3,
              decoration: const InputDecoration(
                labelText: 'Description (Optional)',
                border: OutlineInputBorder(),
              ),
            ),
            const SizedBox(height: 20),
            Row(
              children: [
                Expanded(
                  child: OutlinedButton(
                    onPressed: widget.onCancel,
                    child: const Text('Cancel'),
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: FilledButton(
                    onPressed: _submit,
                    child: Text(isEditing ? 'Update Task' : 'Save Task'),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
