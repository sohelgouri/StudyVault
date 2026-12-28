# StudyVault

**StudyVault** is an Android application designed to help students organize their academic life in one place. It allows users to manage subjects, track assignments, take notes, and access study files seamlessly using a local SQLite database.

## Features

- **Assignments Tracker:** Add, edit, delete, and mark assignments as *Pending* or *Completed* with due date selection.
- **Subjects Management:** Organize coursework by adding and managing different subjects.
- **Notes:** Create and manage study notes for quick revision.
- **Study Library & File Viewer:** Store, manage, and view study files directly within the app.
- **Theme Support:** Built-in theme management via `ThemeManager` for a customized viewing experience.
- **Offline First:** All data is stored locally on the device using **SQLite** (`DatabaseHelper`), so no internet connection is required.

## Tech Stack

- **Language:** Java
- **UI:** XML Layouts (Android View System)
- **Database:** SQLite (`SQLiteDatabase` & `SQLiteOpenHelper`)
- **Build System:** Gradle (Kotlin DSL)
- **IDE:** Android Studio

## Project Structure

```text
com.example.studyvault
├── activities/      # AssignmentsActivity, FileViewerActivity, LibraryActivity, NotesActivity, SettingsActivity, SubjectActivity
├── adapters/        # FileAdapter, NoteAdapter, SubjectAdapter
├── database/        # DatabaseHelper (SQLite)
├── models/          # Note, StudyFile, Subject
├── utils/           # FileManager, FileUtils, ThemeManager
└── MainActivity.java
