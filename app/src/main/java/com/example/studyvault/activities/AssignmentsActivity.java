package com.example.studyvault.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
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
import com.example.studyvault.database.DatabaseHelper;
import com.example.studyvault.models.Subject;
import com.example.studyvault.utils.ThemeManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AssignmentsActivity extends AppCompatActivity {

    private EditText etAssignmentTitle;
    private Button btnSelectDueDate;
    private Button btnAddAssignment;
    private Spinner spinnerAssignmentSubject;
    private ListView listAssignments;
    private TextView tvAssignmentCount;

    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    private ArrayList<Subject> subjectList;
    private ArrayList<String> subjectNames;
    private ArrayList<Integer> assignmentIds;

    private ArrayAdapter<String> assignmentAdapter;

    private String selectedDueDate = "";
    private int editingAssignmentId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignments);

        // System bar spacing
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

        // Initialize views
        etAssignmentTitle = findViewById(R.id.etAssignmentTitle);
        btnSelectDueDate = findViewById(R.id.btnSelectDueDate);
        btnAddAssignment = findViewById(R.id.btnAddAssignment);
        spinnerAssignmentSubject = findViewById(R.id.spinnerAssignmentSubject);
        listAssignments = findViewById(R.id.listAssignments);
        tvAssignmentCount = findViewById(R.id.tvAssignmentCount);

        // Initialize database
        dbHelper = new DatabaseHelper(this);
        database = dbHelper.getWritableDatabase();

        // Load subjects
        loadSubjects();

        // Initialize assignment list
        assignmentIds = new ArrayList<>();
        assignmentAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                new ArrayList<>()
        );
        listAssignments.setAdapter(assignmentAdapter);

        // Select due date
        btnSelectDueDate.setOnClickListener(v -> showDatePicker());

        // Add or update assignment
        btnAddAssignment.setOnClickListener(v -> saveAssignment());

        // Click assignment to change status
        listAssignments.setOnItemClickListener(
                (parent, view, position, id) -> {
                    if (position < assignmentIds.size()) {
                        toggleAssignmentStatus(assignmentIds.get(position));
                    }
                }
        );

        // Long press to edit or delete
        listAssignments.setOnItemLongClickListener(
                (parent, view, position, id) -> {
                    if (position < assignmentIds.size()) {
                        showAssignmentOptions(assignmentIds.get(position));
                    }
                    return true;
                }
        );

        refreshAssignments();
    }

    // LOAD SUBJECTS
    private void loadSubjects() {
        subjectList = dbHelper.getAllSubjects();
        subjectNames = new ArrayList<>();
        subjectNames.add("Select Subject");

        for (Subject subject : subjectList) {
            subjectNames.add(subject.getName());
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                subjectNames
        );
        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerAssignmentSubject.setAdapter(spinnerAdapter);
    }

    // DATE PICKER
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (datePicker, year, month, day) -> {
                    selectedDueDate = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );
                    btnSelectDueDate.setText(selectedDueDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    // SAVE OR UPDATE ASSIGNMENT
    private void saveAssignment() {
        String title = etAssignmentTitle.getText().toString().trim();
        int subjectPosition = spinnerAssignmentSubject.getSelectedItemPosition();

        if (title.isEmpty()) {
            etAssignmentTitle.setError("Enter assignment title");
            etAssignmentTitle.requestFocus();
            return;
        }

        if (subjectPosition <= 0) {
            Toast.makeText(this, "Please select a subject", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDueDate.isEmpty()) {
            Toast.makeText(this, "Please select due date", Toast.LENGTH_SHORT).show();
            return;
        }

        int subjectId = subjectList.get(subjectPosition - 1).getId();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("subject_id", subjectId);
        values.put("due_date", selectedDueDate);

        boolean success;
        if (editingAssignmentId == -1) {
            values.put("status", "Pending");
            long result = database.insert("assignments", null, values);
            success = result != -1;
        } else {
            int result = database.update(
                    "assignments",
                    values,
                    "id=?",
                    new String[]{String.valueOf(editingAssignmentId)}
            );
            success = result > 0;
        }

        if (success) {
            Toast.makeText(
                    this,
                    editingAssignmentId == -1
                            ? "Assignment added successfully"
                            : "Assignment updated successfully",
                    Toast.LENGTH_SHORT
            ).show();
            resetForm();
            refreshAssignments();
        } else {
            Toast.makeText(this, "Unable to save assignment", Toast.LENGTH_SHORT).show();
        }
    }

    // REFRESH ASSIGNMENTS
    private void refreshAssignments() {
        assignmentAdapter.clear();
        assignmentIds.clear();

        Cursor cursor = database.rawQuery(
                "SELECT id, title, due_date, status FROM assignments ORDER BY id DESC",
                null
        );

        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String dueDate = cursor.getString(cursor.getColumnIndexOrThrow("due_date"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));

                assignmentIds.add(id);

                String item = title
                        + "\nDue: " + dueDate
                        + "\nStatus: " + status
                        + "\nTap to change status | Long press for options";

                assignmentAdapter.add(item);
            }
        } finally {
            cursor.close();
        }

        assignmentAdapter.notifyDataSetChanged();
        tvAssignmentCount.setText("Total Assignments: " + assignmentIds.size());
    }

    // CHANGE ASSIGNMENT STATUS
    private void toggleAssignmentStatus(int assignmentId) {
        Cursor cursor = database.rawQuery(
                "SELECT status FROM assignments WHERE id=?",
                new String[]{String.valueOf(assignmentId)}
        );

        String currentStatus = "Pending";
        try {
            if (cursor.moveToFirst()) {
                currentStatus = cursor.getString(0);
            } else {
                return;
            }
        } finally {
            cursor.close();
        }

        String newStatus = "Completed".equalsIgnoreCase(currentStatus)
                ? "Pending"
                : "Completed";

        ContentValues values = new ContentValues();
        values.put("status", newStatus);

        int updated = database.update(
                "assignments",
                values,
                "id=?",
                new String[]{String.valueOf(assignmentId)}
        );

        if (updated > 0) {
            Toast.makeText(this, "Status: " + newStatus, Toast.LENGTH_SHORT).show();
            refreshAssignments();
        }
    }

    // ASSIGNMENT OPTIONS
    private void showAssignmentOptions(int assignmentId) {
        String[] options = {"Edit Assignment", "Delete Assignment"};

        new AlertDialog.Builder(this)
                .setTitle("Assignment Options")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        editAssignment(assignmentId);
                    } else {
                        deleteAssignment(assignmentId);
                    }
                })
                .show();
    }

    // EDIT ASSIGNMENT
    private void editAssignment(int assignmentId) {
        Cursor cursor = database.rawQuery(
                "SELECT title, subject_id, due_date FROM assignments WHERE id=?",
                new String[]{String.valueOf(assignmentId)}
        );

        try {
            if (cursor.moveToFirst()) {
                String title = cursor.getString(0);
                int subjectId = cursor.getInt(1);
                String dueDate = cursor.getString(2);

                editingAssignmentId = assignmentId;
                etAssignmentTitle.setText(title);
                selectedDueDate = dueDate;
                btnSelectDueDate.setText(dueDate);

                for (int i = 0; i < subjectList.size(); i++) {
                    if (subjectList.get(i).getId() == subjectId) {
                        spinnerAssignmentSubject.setSelection(i + 1);
                        break;
                    }
                }

                btnAddAssignment.setText("Update Assignment");
            } else {
                Toast.makeText(this, "Assignment not found", Toast.LENGTH_SHORT).show();
            }
        } finally {
            cursor.close();
        }
    }

    // DELETE ASSIGNMENT
    private void deleteAssignment(int assignmentId) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Assignment")
                .setMessage("Are you sure you want to delete this assignment?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int deleted = database.delete(
                            "assignments",
                            "id=?",
                            new String[]{String.valueOf(assignmentId)}
                    );

                    if (deleted > 0) {
                        if (editingAssignmentId == assignmentId) {
                            resetForm();
                        }
                        Toast.makeText(this, "Assignment deleted", Toast.LENGTH_SHORT).show();
                        refreshAssignments();
                    } else {
                        Toast.makeText(this, "Unable to delete assignment", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // RESET FORM
    private void resetForm() {
        editingAssignmentId = -1;
        etAssignmentTitle.setText("");
        spinnerAssignmentSubject.setSelection(0);
        selectedDueDate = "";
        btnSelectDueDate.setText("Select Due Date");
        btnAddAssignment.setText("Add Assignment");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) {
            loadSubjects();
            refreshAssignments();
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