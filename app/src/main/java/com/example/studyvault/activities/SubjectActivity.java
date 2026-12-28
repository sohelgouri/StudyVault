
package com.example.studyvault.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studyvault.R;
import com.example.studyvault.adapters.SubjectAdapter;
import com.example.studyvault.database.DatabaseHelper;
import com.example.studyvault.models.Subject;
import com.example.studyvault.utils.ThemeManager;

import java.util.ArrayList;

public class SubjectActivity extends AppCompatActivity {

    private EditText etSubjectName;
    private Button btnAddSubject;
    private TextView tvSubjectCount;
    private ListView listSubjects;

    private DatabaseHelper dbHelper;
    private SubjectAdapter adapter;
    private ArrayList<Subject> subjectList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applyTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        // Fix status bar and navigation bar overlap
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
        etSubjectName = findViewById(R.id.etSubjectName);
        btnAddSubject = findViewById(R.id.btnAddSubject);
        tvSubjectCount = findViewById(R.id.tvSubjectCount);
        listSubjects = findViewById(R.id.listSubjects);

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        subjectList = dbHelper.getAllSubjects();

        // Initialize adapter
        adapter = new SubjectAdapter(
                this,
                subjectList,
                new SubjectAdapter.OnSubjectActionListener() {

                    @Override
                    public void onEdit(Subject subject) {
                        editSubject(subject);
                    }

                    @Override
                    public void onDelete(Subject subject) {
                        deleteSubject(subject);
                    }
                }
        );

        listSubjects.setAdapter(adapter);

        // Add subject button
        btnAddSubject.setOnClickListener(v -> addSubject());

        updateCount();
    }

    // ADD SUBJECT
    private void addSubject() {

        String name = etSubjectName.getText()
                .toString()
                .trim();

        if (name.isEmpty()) {
            etSubjectName.setError("Enter subject name");
            etSubjectName.requestFocus();
            return;
        }

        if (isDuplicate(name, -1)) {
            etSubjectName.setError("Subject already exists");
            etSubjectName.requestFocus();
            return;
        }

        boolean inserted = dbHelper.addSubject(name);

        if (inserted) {

            etSubjectName.setText("");
            refreshSubjects();

            Toast.makeText(
                    this,
                    "Subject added successfully",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Unable to add subject",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // CHECK DUPLICATE SUBJECT
    private boolean isDuplicate(String name, int excludeId) {

        for (Subject subject : subjectList) {

            if (subject.getId() != excludeId &&
                    subject.getName().equalsIgnoreCase(name)) {

                return true;
            }
        }

        return false;
    }

    // EDIT SUBJECT
    private void editSubject(Subject subject) {

        EditText input = new EditText(this);
        input.setText(subject.getName());
        input.setSingleLine(true);
        input.setHint("Enter subject name");
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle("Edit Subject")
                .setView(input)
                .setPositiveButton("Update", (dialog, which) -> {

                    String newName = input.getText()
                            .toString()
                            .trim();

                    if (newName.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Subject name cannot be empty",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (isDuplicate(newName, subject.getId())) {

                        Toast.makeText(
                                this,
                                "Subject already exists",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    boolean updated = dbHelper.updateSubject(
                            subject.getId(),
                            newName
                    );

                    if (updated) {

                        refreshSubjects();

                        Toast.makeText(
                                this,
                                "Subject updated successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to update subject",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // DELETE SUBJECT
    private void deleteSubject(Subject subject) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Subject")
                .setMessage(
                        "Are you sure you want to delete "
                                + subject.getName() + "?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = dbHelper.deleteSubject(
                            subject.getId()
                    );

                    if (deleted) {

                        refreshSubjects();

                        Toast.makeText(
                                this,
                                "Subject deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to delete subject",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // REFRESH SUBJECT LIST
    private void refreshSubjects() {

        subjectList.clear();
        subjectList.addAll(dbHelper.getAllSubjects());

        adapter.notifyDataSetChanged();

        updateCount();
    }

    // UPDATE SUBJECT COUNT
    private void updateCount() {

        tvSubjectCount.setText(
                "Total Subjects: " + subjectList.size()
        );
    }

    @Override
    protected void onDestroy() {

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
