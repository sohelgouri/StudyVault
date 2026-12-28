
package com.example.studyvault.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeManager {

    private static final String PREF_NAME = "StudyVaultSettings";
    private static final String THEME_KEY = "dark_mode";

    // Apply saved theme when app starts
    public static void applyTheme(Context context) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );

        boolean isDark = prefs.getBoolean(THEME_KEY, false);

        AppCompatDelegate.setDefaultNightMode(
                isDark
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    // Check current saved theme
    public static boolean isDarkMode(Context context) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );

        return prefs.getBoolean(THEME_KEY, false);
    }

    // Save and apply selected theme
    public static void setDarkMode(Context context, boolean enabled) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );

        prefs.edit()
                .putBoolean(THEME_KEY, enabled)
                .apply();

        AppCompatDelegate.setDefaultNightMode(
                enabled
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
