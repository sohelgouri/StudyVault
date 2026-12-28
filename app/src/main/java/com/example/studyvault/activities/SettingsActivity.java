
package com.example.studyvault.activities;

import android.os.Bundle;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studyvault.R;
import com.example.studyvault.utils.ThemeManager;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchDarkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applyTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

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

        // Initialize Dark Mode Switch
        switchDarkMode = findViewById(R.id.switchDarkMode);

        // Load saved theme setting
        switchDarkMode.setChecked(
                ThemeManager.isDarkMode(this)
        );

        // Change and save theme
        switchDarkMode.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    ThemeManager.setDarkMode(this, isChecked);
                }
        );
    }
}
