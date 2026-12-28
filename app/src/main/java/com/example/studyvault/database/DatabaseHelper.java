
package com.example.studyvault.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studyvault.models.Note;
import com.example.studyvault.models.StudyFile;
import com.example.studyvault.models.Subject;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StudyVault.db";
    private static final int DATABASE_VERSION = 2;

    // Table names
    private static final String TABLE_SUBJECTS = "subjects";
    private static final String TABLE_NOTES = "notes";
    private static final String TABLE_MATERIALS = "materials";
    private static final String TABLE_ASSIGNMENTS = "assignments";
    private static final String TABLE_STUDY_FILES = "study_files";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + TABLE_SUBJECTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_NOTES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "subject_id INTEGER, " +
                "content TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_MATERIALS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "subject_id INTEGER, " +
                "file_path TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_ASSIGNMENTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "subject_id INTEGER, " +
                "due_date TEXT, " +
                "status TEXT DEFAULT 'Pending')");

        createStudyFilesTable(db);
    }

    private void createStudyFilesTable(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_STUDY_FILES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "file_name TEXT NOT NULL, " +
                "file_path TEXT NOT NULL, " +
                "mime_type TEXT, " +
                "file_size INTEGER, " +
                "subject_id INTEGER DEFAULT -1, " +
                "date_added TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            createStudyFilesTable(db);
        }
    }

    // ================= SUBJECT METHODS =================

    public boolean addSubject(String name) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);

        return db.insert(TABLE_SUBJECTS, null, values) != -1;
    }

    public ArrayList<Subject> getAllSubjects() {

        ArrayList<Subject> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_SUBJECTS + " ORDER BY name ASC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(new Subject(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("name"))
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public boolean updateSubject(int id, String name) {

        ContentValues values = new ContentValues();
        values.put("name", name);

        return getWritableDatabase().update(
                TABLE_SUBJECTS,
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public boolean deleteSubject(int id) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("subject_id", -1);

        db.update(TABLE_NOTES, values, "subject_id=?",
                new String[]{String.valueOf(id)});

        db.update(TABLE_STUDY_FILES, values, "subject_id=?",
                new String[]{String.valueOf(id)});

        db.update(TABLE_MATERIALS, values, "subject_id=?",
                new String[]{String.valueOf(id)});

        db.update(TABLE_ASSIGNMENTS, values, "subject_id=?",
                new String[]{String.valueOf(id)});

        return db.delete(
                TABLE_SUBJECTS,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    // ================= NOTE METHODS =================

    public boolean addNote(Note note) {

        ContentValues values = new ContentValues();
        values.put("title", note.getTitle());
        values.put("subject_id", note.getSubjectId());
        values.put("content", note.getContent());

        return getWritableDatabase().insert(
                TABLE_NOTES, null, values
        ) != -1;
    }

    public ArrayList<Note> getAllNotes() {

        ArrayList<Note> list = new ArrayList<>();

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_NOTES + " ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(readNote(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public ArrayList<Note> getNotesBySubject(int subjectId) {

        ArrayList<Note> list = new ArrayList<>();

        Cursor cursor = getReadableDatabase().query(
                TABLE_NOTES,
                null,
                "subject_id=?",
                new String[]{String.valueOf(subjectId)},
                null, null,
                "id DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(readNote(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public boolean updateNote(Note note) {

        ContentValues values = new ContentValues();
        values.put("title", note.getTitle());
        values.put("subject_id", note.getSubjectId());
        values.put("content", note.getContent());

        return getWritableDatabase().update(
                TABLE_NOTES,
                values,
                "id=?",
                new String[]{String.valueOf(note.getId())}
        ) > 0;
    }

    public boolean deleteNote(int id) {

        return getWritableDatabase().delete(
                TABLE_NOTES,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public ArrayList<Note> searchNotes(String query) {

        ArrayList<Note> list = new ArrayList<>();

        Cursor cursor = getReadableDatabase().query(
                TABLE_NOTES,
                null,
                "title LIKE ? OR content LIKE ?",
                new String[]{"%" + query + "%", "%" + query + "%"},
                null, null,
                "id DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(readNote(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    private Note readNote(Cursor cursor) {

        return new Note(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getInt(cursor.getColumnIndexOrThrow("subject_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("content"))
        );
    }

    // ================= STUDY FILE METHODS =================

    public boolean addStudyFile(StudyFile file) {

        ContentValues values = new ContentValues();

        values.put("file_name", file.getFileName());
        values.put("file_path", file.getFilePath());
        values.put("mime_type", file.getMimeType());
        values.put("file_size", file.getFileSize());
        values.put("subject_id", file.getSubjectId());
        values.put("date_added", file.getDateAdded());

        long result = getWritableDatabase().insert(
                TABLE_STUDY_FILES,
                null,
                values
        );

        if (result == -1) {
            return false;
        }

        file.setId((int) result);
        return true;
    }

    public ArrayList<StudyFile> getAllStudyFiles() {

        ArrayList<StudyFile> list = new ArrayList<>();

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_STUDY_FILES +
                        " ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(readStudyFile(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public ArrayList<StudyFile> getStudyFilesBySubject(int subjectId) {

        ArrayList<StudyFile> list = new ArrayList<>();

        Cursor cursor = getReadableDatabase().query(
                TABLE_STUDY_FILES,
                null,
                "subject_id=?",
                new String[]{String.valueOf(subjectId)},
                null, null,
                "id DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(readStudyFile(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public ArrayList<StudyFile> searchStudyFiles(String query) {

        ArrayList<StudyFile> list = new ArrayList<>();

        Cursor cursor = getReadableDatabase().query(
                TABLE_STUDY_FILES,
                null,
                "file_name LIKE ?",
                new String[]{"%" + query + "%"},
                null, null,
                "id DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(readStudyFile(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public StudyFile getStudyFileById(int id) {

        Cursor cursor = getReadableDatabase().query(
                TABLE_STUDY_FILES,
                null,
                "id=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        StudyFile file = null;

        if (cursor.moveToFirst()) {
            file = readStudyFile(cursor);
        }

        cursor.close();
        return file;
    }

    private StudyFile readStudyFile(Cursor cursor) {

        return new StudyFile(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("file_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("file_path")),
                cursor.getString(cursor.getColumnIndexOrThrow("mime_type")),
                cursor.getLong(cursor.getColumnIndexOrThrow("file_size")),
                cursor.getInt(cursor.getColumnIndexOrThrow("subject_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("date_added"))
        );
    }

    public boolean deleteStudyFile(int id) {

        return getWritableDatabase().delete(
                TABLE_STUDY_FILES,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public int getStudyFileCount() {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_STUDY_FILES,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    // ================= COUNT METHODS =================

    public int getSubjectCount() {
        return getCount(TABLE_SUBJECTS);
    }

    public int getNoteCount() {
        return getCount(TABLE_NOTES);
    }

    private int getCount(String table) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + table,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public boolean addNote(String title, int subjectId, String content) {

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("subject_id", subjectId);
        values.put("content", content);

        long result = getWritableDatabase().insert(
                "notes",
                null,
                values
        );

        return result != -1;
    }

    public boolean updateNote(
            int id,
            String title,
            int subjectId,
            String content) {

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("subject_id", subjectId);
        values.put("content", content);

        int result = getWritableDatabase().update(
                "notes",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

}
