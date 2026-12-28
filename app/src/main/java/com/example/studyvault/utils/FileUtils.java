
package com.example.studyvault.utils;

import android.webkit.MimeTypeMap;

import java.util.Locale;

public class FileUtils {

    private FileUtils() {
        // Utility class
    }

    // Get file extension
    public static String getFileExtension(String fileName) {

        if (fileName == null || fileName.trim().isEmpty()) {
            return "";
        }

        int dotIndex = fileName.lastIndexOf(".");

        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            return "";
        }

        return fileName.substring(dotIndex + 1)
                .toLowerCase(Locale.ROOT);
    }

    // Get MIME type
    public static String getMimeType(String fileName) {

        String extension = getFileExtension(fileName);

        if (extension.isEmpty()) {
            return "application/octet-stream";
        }

        String mimeType = MimeTypeMap.getSingleton()
                .getMimeTypeFromExtension(extension);

        return mimeType != null
                ? mimeType
                : "application/octet-stream";
    }

    // Check supported file types
    public static boolean isSupportedFile(String fileName) {

        String extension = getFileExtension(fileName);

        switch (extension) {

            case "pdf":
            case "jpg":
            case "jpeg":
            case "png":
            case "webp":
            case "gif":
            case "bmp":

            case "ppt":
            case "pptx":

            case "doc":
            case "docx":

            case "txt":

            case "xls":
            case "xlsx":

                return true;

            default:
                return false;
        }
    }

    // Get readable file size
    public static String getReadableFileSize(long size) {

        if (size <= 0) {
            return "0 B";
        }

        final String[] units = {
                "B", "KB", "MB", "GB", "TB"
        };

        int unitIndex = 0;
        double fileSize = size;

        while (fileSize >= 1024 && unitIndex < units.length - 1) {

            fileSize = fileSize / 1024.0;
            unitIndex++;
        }

        return String.format(
                Locale.getDefault(),
                "%.2f %s",
                fileSize,
                units[unitIndex]
        );
    }

    // Get file category
    public static String getFileCategory(String fileName) {

        String extension = getFileExtension(fileName);

        switch (extension) {

            case "pdf":
                return "PDF";

            case "jpg":
            case "jpeg":
            case "png":
            case "webp":
            case "gif":
            case "bmp":
                return "Image";

            case "ppt":
            case "pptx":
                return "Presentation";

            case "doc":
            case "docx":
            case "txt":
                return "Document";

            case "xls":
            case "xlsx":
                return "Spreadsheet";

            default:
                return "Unknown";
        }
    }
}
