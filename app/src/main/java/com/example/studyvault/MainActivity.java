
package com.example.studyvault;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studyvault.activities.SubjectActivity;
import com.example.studyvault.activities.NotesActivity;
import com.example.studyvault.activities.SettingsActivity;
import com.example.studyvault.activities.LibraryActivity;
import com.example.studyvault.activities.AssignmentsActivity;

import com.example.studyvault.database.DatabaseHelper;
import com.example.studyvault.utils.ThemeManager;

public class MainActivity extends AppCompatActivity {

    private Button btnSubjects, btnNotes, btnLibrary;
    private Button btnAssignments, btnProgress;
    private Button btnSettings, btnNotifications;

    private TextView tvDashboardSubjects, tvDashboardNotes;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applyTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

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

        dbHelper = new DatabaseHelper(this);

        // Initialize buttons
        btnSubjects = findViewById(R.id.btnSubjects);
        btnNotes = findViewById(R.id.btnNotes);
        btnLibrary = findViewById(R.id.btnLibrary);
        btnAssignments = findViewById(R.id.btnAssignments);
        btnProgress = findViewById(R.id.btnProgress);

        btnSettings = findViewById(R.id.btnSettings);
        btnNotifications = findViewById(R.id.btnNotifications);

        // Dashboard counters
        tvDashboardSubjects = findViewById(R.id.tvDashboardSubjects);
        tvDashboardNotes = findViewById(R.id.tvDashboardNotes);

        // Subjects
        btnSubjects.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    SubjectActivity.class
            ));
        });

        // Notes
        btnNotes.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    NotesActivity.class
            ));
        });

        // Library
        btnLibrary.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    LibraryActivity.class
            ));
        });

        // Assignments
        btnAssignments.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AssignmentsActivity.class
            ));
        });

        // Settings
        btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    SettingsActivity.class
            ));
        });

        // Notifications
        btnNotifications.setOnClickListener(v ->
                showMessage("No new notifications")
        );

        // Study Progress (Pending)
        btnProgress.setOnClickListener(v ->
                showMessage("Study Progress coming soon")
        );
    }

    private void loadDashboardData() {

        int totalSubjects = dbHelper.getAllSubjects().size();
        int totalNotes = dbHelper.getAllNotes().size();

        tvDashboardSubjects.setText(String.valueOf(totalSubjects));
        tvDashboardNotes.setText(String.valueOf(totalNotes));
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && tvDashboardSubjects != null) {
            loadDashboardData();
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
