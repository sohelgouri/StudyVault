
package com.example.studyvault.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studyvault.R;
import com.example.studyvault.adapters.FileAdapter;
import com.example.studyvault.database.DatabaseHelper;
import com.example.studyvault.models.StudyFile;
import com.example.studyvault.models.Subject;
import com.example.studyvault.utils.FileManager;
import com.example.studyvault.utils.ThemeManager;

import java.util.ArrayList;
import java.util.Locale;

public class LibraryActivity extends AppCompatActivity {

    private Button btnSelectFile;
    private EditText etSearchFiles;
    private ListView listFiles;
    private TextView tvFilesCount;
    private Spinner spinnerFileSubject;

    private DatabaseHelper dbHelper;
    private FileAdapter adapter;

    private ArrayList<StudyFile> fileList;
    private ArrayList<StudyFile> allFiles;
    private ArrayList<Subject> subjectList;
    private ArrayList<String> subjectNames;

    private ActivityResultLauncher<String[]> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_library);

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

        btnSelectFile = findViewById(R.id.btnSelectFile);
        etSearchFiles = findViewById(R.id.etSearchFiles);
        listFiles = findViewById(R.id.listFiles);
        tvFilesCount = findViewById(R.id.tvFilesCount);
        spinnerFileSubject = findViewById(R.id.spinnerFileSubject);

        dbHelper = new DatabaseHelper(this);

        loadSubjects();

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                this::onFileSelected
        );

        fileList = new ArrayList<>();
        allFiles = new ArrayList<>();

        adapter = new FileAdapter(
                this,
                fileList,
                new FileAdapter.OnFileActionListener() {

                    @Override
                    public void onOpen(StudyFile studyFile) {
                        openFile(studyFile);
                    }

                    @Override
                    public void onDelete(StudyFile studyFile) {
                        deleteFile(studyFile);
                    }
                }
        );

        listFiles.setAdapter(adapter);

        btnSelectFile.setOnClickListener(v -> selectFile());

        spinnerFileSubject.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {

                        filterFiles();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        etSearchFiles.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                filterFiles();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        refreshFiles();
    }

    private void loadSubjects() {

        subjectList = dbHelper.getAllSubjects();

        subjectNames = new ArrayList<>();
        subjectNames.add("All Subjects");

        for (Subject subject : subjectList) {
            subjectNames.add(subject.getName());
        }

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                subjectNames
        );

        subjectAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerFileSubject.setAdapter(subjectAdapter);
        spinnerFileSubject.setSelection(0);
    }

    private void selectFile() {

        int position = spinnerFileSubject.getSelectedItemPosition();

        if (position <= 0) {
            Toast.makeText(
                    this,
                    "Select a subject before uploading",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        filePickerLauncher.launch(new String[]{
                "application/pdf",
                "image/*",
                "application/vnd.ms-powerpoint",
                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "text/plain",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        });
    }

    private void onFileSelected(Uri uri) {

        if (uri == null) {
            return;
        }

        int position = spinnerFileSubject.getSelectedItemPosition();

        if (position <= 0 || position > subjectList.size()) {
            Toast.makeText(
                    this,
                    "Please select a valid subject",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Subject selectedSubject = subjectList.get(position - 1);

        StudyFile studyFile = FileManager.saveFile(
                this,
                uri,
                selectedSubject.getId()
        );

        if (studyFile == null) {
            Toast.makeText(
                    this,
                    "Unable to save file",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        boolean saved = dbHelper.addStudyFile(studyFile);

        if (saved) {
            Toast.makeText(
                    this,
                    "File saved under " + selectedSubject.getName(),
                    Toast.LENGTH_SHORT
            ).show();

            refreshFiles();

        } else {
            FileManager.deleteFile(studyFile);

            Toast.makeText(
                    this,
                    "Unable to save file details",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void refreshFiles() {

        allFiles = dbHelper.getAllStudyFiles();

        filterFiles();
    }

    private void filterFiles() {

        if (allFiles == null || adapter == null) {
            return;
        }

        fileList = new ArrayList<>();

        int selectedPosition = spinnerFileSubject.getSelectedItemPosition();

        int selectedSubjectId = -1;

        if (selectedPosition > 0
                && subjectList != null
                && selectedPosition <= subjectList.size()) {

            selectedSubjectId = subjectList
                    .get(selectedPosition - 1)
                    .getId();
        }

        String query = etSearchFiles.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        for (StudyFile file : allFiles) {

            boolean subjectMatches =
                    selectedSubjectId == -1
                            || file.getSubjectId() == selectedSubjectId;

            boolean searchMatches =
                    file.getFileName() != null
                            && file.getFileName()
                            .toLowerCase(Locale.ROOT)
                            .contains(query);

            if (subjectMatches && searchMatches) {
                fileList.add(file);
            }
        }

        adapter.updateList(fileList);
        updateCount(fileList.size());
    }

    private void openFile(StudyFile studyFile) {

        if (!FileManager.isFileAvailable(studyFile)) {
            Toast.makeText(
                    this,
                    "File not found",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                this,
                FileViewerActivity.class
        );

        intent.putExtra(
                "study_file_id",
                studyFile.getId()
        );

        startActivity(intent);
    }

    private void deleteFile(StudyFile studyFile) {

        new AlertDialog.Builder(this)
                .setTitle("Delete File")
                .setMessage("Delete " + studyFile.getFileName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = dbHelper.deleteStudyFile(
                            studyFile.getId()
                    );

                    if (deleted) {

                        FileManager.deleteFile(studyFile);

                        Toast.makeText(
                                this,
                                "File deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        refreshFiles();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to delete file record",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateCount(int count) {

        tvFilesCount.setText("Showing Files: " + count);
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (dbHelper != null && adapter != null) {
            refreshFiles();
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
