# StudyMate — Student Task & Study Planner

A modern, minimalist **Student Task & Study Planner** application designed for university students to organize, manage, and track assignments, lab reports, quizzes, examinations, presentations, and projects.

---

## Project Contents in This ZIP Archive

1. **Native Android Application (`/app/src/main/java/com/example/`)**
   - Built with **Kotlin & Jetpack Compose (Material 3)** — runs directly in Android Studio or the AI Studio Streaming Emulator.
   - Folder Structure:
     - `models/Task.kt` — `Task` data model with unique ID, priority (`Low`, `Medium`, `High`), category, deadline, and completion status (`Pending` / `Completed`).
     - `screens/HomeScreen.kt` — Home Dashboard with live statistics, completion progress, upcoming deadlines, and recently created tasks.
     - `screens/TaskListScreen.kt` — Dedicated Task List with real-time search by title, filter chips (`All Tasks`, `Pending`, `Completed`), and deadline sorting (`Earliest Deadline` / `Latest Deadline`).
     - `screens/AddEditTaskScreen.kt` — Task creation & editing form with validation and date picker.
     - `screens/TaskDetailSheet.kt` — Complete task details bottom sheet with status toggle, edit, and delete actions.
     - `screens/SettingsScreen.kt` — Application info, greeting customization, dark mode toggle, and Stage 1 in-memory task controls.
     - `widgets/TaskCard.kt` & `widgets/StatCard.kt` — Reusable Material 3 cards, priority/status badges, and delete confirmation dialog.
     - `utils/DateUtils.kt` — Date formatting, relative deadline calculation, and sample university CSE tasks.

2. **Flutter & Dart Implementation (`/flutter_studymate/`)**
   - Built with **Flutter Material 3** and basic `setState()` state management backed by an in-memory `List<Task>`.
   - Folder Structure:
     - `lib/main.dart` — Root `StatefulWidget` holding `final List<Task> _tasks` and the 4-tab `NavigationBar`.
     - `lib/models/task.dart` — Dart `Task` class with unique `id`.
     - `lib/screens/home_screen.dart` — Home Dashboard with dynamically calculated statistics.
     - `lib/screens/task_list_screen.dart` — Search, filter, and sort pipeline.
     - `lib/screens/add_edit_task_screen.dart` — Validated `Form` and `showDatePicker`.
     - `lib/screens/task_detail_screen.dart` — Complete task detail sheet.
     - `lib/screens/settings_screen.dart` — Settings and Stage 1 in-memory storage notice.
     - `lib/widgets/task_card.dart` — Reusable task card widget.
     - `lib/utils/date_formatter.dart` — Pure Dart date utilities and initial sample tasks.
   - **How to run the Flutter version locally:**
     ```bash
     cd flutter_studymate
     flutter create . --platforms=android
     flutter run
     ```
