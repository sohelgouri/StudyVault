
package com.example.studyvault.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studyvault.R;
import com.example.studyvault.adapters.NoteAdapter;
import com.example.studyvault.database.DatabaseHelper;
import com.example.studyvault.models.Note;
import com.example.studyvault.models.Subject;
import com.example.studyvault.utils.ThemeManager;

import java.util.ArrayList;

public class NotesActivity extends AppCompatActivity {

    private EditText etNoteTitle, etNoteContent, etSearchNotes;
    private Spinner spinnerNoteSubject;
    private Button btnSaveNote, btnCancelEdit;
    private ListView listNotes;
    private TextView tvNotesCount;

    private DatabaseHelper dbHelper;
    private NoteAdapter adapter;

    private ArrayList<Note> noteList;
    private ArrayList<Subject> subjectList;
    private ArrayList<String> subjectNames;

    private int editingNoteId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applyTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        // Window Insets
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(android.R.id.content),
                (view, windowInsets) -> {

                    Insets systemBars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return windowInsets;
                }
        );

        // Initialize Views
        etNoteTitle = findViewById(R.id.etNoteTitle);
        etNoteContent = findViewById(R.id.etNoteContent);
        etSearchNotes = findViewById(R.id.etSearchNotes);

        spinnerNoteSubject = findViewById(R.id.spinnerNoteSubject);

        btnSaveNote = findViewById(R.id.btnSaveNote);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        listNotes = findViewById(R.id.listNotes);
        tvNotesCount = findViewById(R.id.tvNotesCount);

        // Database
        dbHelper = new DatabaseHelper(this);

        // Load Subjects
        loadSubjects();

        // Load Notes
        noteList = dbHelper.getAllNotes();

        // Initialize Adapter
        adapter = new NoteAdapter(
                this,
                noteList,
                new NoteAdapter.OnNoteActionListener() {

                    @Override
                    public void onEdit(Note note) {
                        editNote(note);
                    }

                    @Override
                    public void onDelete(Note note) {
                        deleteNote(note);
                    }
                }
        );

        listNotes.setAdapter(adapter);

        // Save Note
        btnSaveNote.setOnClickListener(v -> saveNote());

        // Cancel Editing
        btnCancelEdit.setOnClickListener(v -> resetForm());

        // Search Notes
        etSearchNotes.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                searchNotes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        refreshNotes();
    }

    // LOAD SUBJECTS
    private void loadSubjects() {

        subjectList = dbHelper.getAllSubjects();
        subjectNames = new ArrayList<>();

        subjectNames.add("Select Subject");

        for (Subject subject : subjectList) {
            subjectNames.add(subject.getName());
        }

        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        subjectNames
                );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerNoteSubject.setAdapter(spinnerAdapter);
        spinnerNoteSubject.setSelection(0);
    }

    // SAVE NOTE
    private void saveNote() {

        String title = etNoteTitle.getText()
                .toString().trim();

        String content = etNoteContent.getText()
                .toString().trim();

        int position = spinnerNoteSubject.getSelectedItemPosition();

        if (title.isEmpty()) {
            etNoteTitle.setError("Enter note title");
            etNoteTitle.requestFocus();
            return;
        }

        if (content.isEmpty()) {
            etNoteContent.setError("Enter note content");
            etNoteContent.requestFocus();
            return;
        }

        if (position <= 0 || subjectList == null
                || position > subjectList.size()) {

            Toast.makeText(
                    this,
                    "Please select a subject",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int subjectId = subjectList.get(position - 1).getId();

        boolean success;

        if (editingNoteId == -1) {

            success = dbHelper.addNote(
                    title,
                    subjectId,
                    content
            );

        } else {

            success = dbHelper.updateNote(
                    editingNoteId,
                    title,
                    subjectId,
                    content
            );
        }

        if (success) {

            Toast.makeText(
                    this,
                    editingNoteId == -1
                            ? "Note saved successfully"
                            : "Note updated successfully",
                    Toast.LENGTH_SHORT
            ).show();

            resetForm();
            refreshNotes();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save note",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // EDIT NOTE
    private void editNote(Note note) {

        editingNoteId = note.getId();

        etNoteTitle.setText(note.getTitle());
        etNoteContent.setText(note.getContent());

        for (int i = 0; i < subjectList.size(); i++) {

            if (subjectList.get(i).getId() == note.getSubjectId()) {
                spinnerNoteSubject.setSelection(i + 1);
                break;
            }
        }

        btnSaveNote.setText("Update Note");
        btnCancelEdit.setVisibility(View.VISIBLE);

        etNoteTitle.requestFocus();
    }

    // DELETE NOTE
    private void deleteNote(Note note) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete "
                        + note.getTitle() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = dbHelper.deleteNote(note.getId());

                    if (deleted) {

                        if (editingNoteId == note.getId()) {
                            resetForm();
                        }

                        refreshNotes();

                        Toast.makeText(
                                this,
                                "Note deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to delete note",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // SEARCH NOTES
    private void searchNotes(String query) {

        ArrayList<Note> results;

        if (query.trim().isEmpty()) {
            results = dbHelper.getAllNotes();
        } else {
            results = dbHelper.searchNotes(query.trim());
        }

        adapter.updateList(results);
        updateCount(results.size());
    }

    // REFRESH NOTES
    private void refreshNotes() {

        noteList = dbHelper.getAllNotes();

        adapter.updateList(noteList);

        updateCount(noteList.size());
    }

    // UPDATE COUNT
    private void updateCount(int count) {

        tvNotesCount.setText("Total Notes: " + count);
    }

    // RESET FORM
    private void resetForm() {

        editingNoteId = -1;

        etNoteTitle.setText("");
        etNoteContent.setText("");

        spinnerNoteSubject.setSelection(0);

        btnSaveNote.setText("Save Note");
        btnCancelEdit.setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null) {
            loadSubjects();
            refreshNotes();
        }
    }

    @Override
    protected void onDestroy() {

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
