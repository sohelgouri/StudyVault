
package com.example.studyvault.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import com.example.studyvault.models.StudyFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class FileManager {

    private static final String DIRECTORY_NAME = "study_files";

    private FileManager() {
        // Utility class
    }

    // SAVE FILE FROM URI TO APP STORAGE
    public static StudyFile saveFile(
            Context context,
            Uri uri,
            int subjectId) {

        if (context == null || uri == null) {
            return null;
        }

        ContentResolver resolver = context.getContentResolver();

        String originalName = getFileName(resolver, uri);

        if (originalName == null || originalName.trim().isEmpty()) {
            originalName = "StudyFile";
        }

        if (!FileUtils.isSupportedFile(originalName)) {
            return null;
        }

        String mimeType = resolver.getType(uri);

        if (mimeType == null || mimeType.isEmpty()) {
            mimeType = FileUtils.getMimeType(originalName);
        }

        File directory = new File(
                context.getFilesDir(),
                DIRECTORY_NAME
        );

        if (!directory.exists() && !directory.mkdirs()) {
            return null;
        }

        String safeName = originalName.replaceAll(
                "[^a-zA-Z0-9._-]",
                "_"
        );

        String storedName =
                UUID.randomUUID().toString() + "_" + safeName;

        File destination = new File(directory, storedName);

        try (
                InputStream inputStream =
                        resolver.openInputStream(uri);

                FileOutputStream outputStream =
                        new FileOutputStream(destination)
        ) {

            if (inputStream == null) {
                return null;
            }

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            outputStream.flush();

            long fileSize = destination.length();

            String dateAdded = new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm",
                    Locale.getDefault()
            ).format(new Date());

            return new StudyFile(
                    0,
                    originalName,
                    destination.getAbsolutePath(),
                    mimeType,
                    fileSize,
                    subjectId,
                    dateAdded
            );

        } catch (IOException | SecurityException e) {

            if (destination.exists()) {
                destination.delete();
            }

            e.printStackTrace();
            return null;
        }
    }

    // GET ORIGINAL FILE NAME
    private static String getFileName(
            ContentResolver resolver,
            Uri uri) {

        Cursor cursor = null;

        try {

            cursor = resolver.query(
                    uri,
                    new String[]{
                            OpenableColumns.DISPLAY_NAME
                    },
                    null,
                    null,
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {

                int index = cursor.getColumnIndex(
                        OpenableColumns.DISPLAY_NAME
                );

                if (index >= 0) {
                    return cursor.getString(index);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }

        return null;
    }

    // GET SAVED FILE
    public static File getFile(StudyFile studyFile) {

        if (studyFile == null ||
                studyFile.getFilePath() == null) {
            return null;
        }

        return new File(studyFile.getFilePath());
    }

    // CHECK FILE EXISTS
    public static boolean isFileAvailable(StudyFile studyFile) {

        File file = getFile(studyFile);

        return file != null && file.exists() && file.isFile();
    }

    // DELETE SAVED FILE
    public static boolean deleteFile(StudyFile studyFile) {

        File file = getFile(studyFile);

        if (file == null) {
            return false;
        }

        return !file.exists() || file.delete();
    }

    // GET STORAGE DIRECTORY
    public static File getStorageDirectory(Context context) {

        File directory = new File(
                context.getFilesDir(),
                DIRECTORY_NAME
        );

        if (!directory.exists()) {
            directory.mkdirs();
        }

        return directory;
    }
}
