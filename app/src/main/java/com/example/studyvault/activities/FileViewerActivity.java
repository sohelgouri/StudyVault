
package com.example.studyvault.activities;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studyvault.R;
import com.example.studyvault.database.DatabaseHelper;
import com.example.studyvault.models.StudyFile;
import com.example.studyvault.utils.FileManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.IOException;

public class FileViewerActivity extends AppCompatActivity {

    TextView tvFileTitle;
    TextView textPreview;
    ImageView imagePreview;
    Button btnOpenExternal;

    DatabaseHelper dbHelper;
    StudyFile studyFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_viewer);

        // Status bar and navigation bar fix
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
        tvFileTitle = findViewById(R.id.tvFileTitle);
        textPreview = findViewById(R.id.textPreview);
        imagePreview = findViewById(R.id.imagePreview);
        btnOpenExternal = findViewById(R.id.btnOpenExternal);

        dbHelper = new DatabaseHelper(this);

        // Get file ID
        int fileId = getIntent().getIntExtra(
                "study_file_id", -1
        );

        if (fileId == -1) {
            showError("Invalid file");
            return;
        }

        studyFile = dbHelper.getStudyFileById(fileId);

        if (studyFile == null) {
            showError("File details not found");
            return;
        }

        File file = FileManager.getFile(studyFile);

        if (file == null || !file.exists()) {
            showError("Saved file not found");
            return;
        }

        tvFileTitle.setText(studyFile.getFileName());

        // Open external button
        btnOpenExternal.setOnClickListener(v -> openExternally());

        displayFile(file);
    }

    // DISPLAY FILE
    private void displayFile(File file) {

        String mimeType = studyFile.getMimeType();

        if (mimeType == null) {
            mimeType = "application/octet-stream";
        }

        // IMAGE PREVIEW
        if (mimeType.startsWith("image/")) {

            imagePreview.setVisibility(View.VISIBLE);
            textPreview.setVisibility(View.GONE);
            btnOpenExternal.setVisibility(View.GONE);

            imagePreview.setImageBitmap(
                    BitmapFactory.decodeFile(file.getAbsolutePath())
            );

            return;
        }

        // TEXT FILE PREVIEW
        if ("text/plain".equals(mimeType)) {

            imagePreview.setVisibility(View.GONE);
            textPreview.setVisibility(View.VISIBLE);
            btnOpenExternal.setVisibility(View.GONE);

            readTextFile(file);

            return;
        }

        // PDF, PPT, DOC AND OTHER FILES
        imagePreview.setVisibility(View.GONE);
        textPreview.setVisibility(View.VISIBLE);
        btnOpenExternal.setVisibility(View.VISIBLE);

        textPreview.setText(
                "Preview is not available inside StudyVault.\n\n" +
                        "Tap the button below to open this file " +
                        "using a compatible app."
        );

        btnOpenExternal.setText("Open File");
    }

    // READ TEXT FILE
    private void readTextFile(File file) {

        if (file.length() > 2 * 1024 * 1024) {

            textPreview.setText(
                    "This text file is too large for internal preview."
            );

            btnOpenExternal.setVisibility(View.VISIBLE);
            return;
        }

        StringBuilder content = new StringBuilder();

        try (
                FileInputStream inputStream =
                        new FileInputStream(file);

                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(inputStream, "UTF-8")
                        )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }

            textPreview.setText(content.toString());

        } catch (IOException e) {

            textPreview.setText("Unable to read this text file.");

            Toast.makeText(
                    this,
                    "Error reading file",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // OPEN FILE USING EXTERNAL APP
    private void openExternally() {

        if (studyFile == null) {
            return;
        }

        File file = FileManager.getFile(studyFile);

        if (file == null || !file.exists()) {

            showError("File not found");
            return;
        }

        try {

            Uri fileUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    file
            );

            String mimeType = studyFile.getMimeType();

            if (mimeType == null || mimeType.isEmpty()) {
                mimeType = "*/*";
            }

            Intent intent = new Intent(
                    Intent.ACTION_VIEW
            );

            intent.setDataAndType(fileUri, mimeType);

            intent.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );

            startActivity(
                    Intent.createChooser(
                            intent,
                            "Open file with"
                    )
            );

        } catch (ActivityNotFoundException e) {

            Toast.makeText(
                    this,
                    "No compatible app found",
                    Toast.LENGTH_LONG
            ).show();

        } catch (IllegalArgumentException e) {

            Toast.makeText(
                    this,
                    "File sharing configuration is missing",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // SHOW ERROR
    private void showError(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();

        finish();
    }

    @Override
    protected void onDestroy() {

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
