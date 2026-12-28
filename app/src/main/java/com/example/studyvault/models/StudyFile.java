
package com.example.studyvault.models;

public class StudyFile {

    private int id;
    private String fileName;
    private String filePath;
    private String mimeType;
    private long fileSize;
    private int subjectId;
    private String dateAdded;

    // Constructor
    public StudyFile(
            int id,
            String fileName,
            String filePath,
            String mimeType,
            long fileSize,
            int subjectId,
            String dateAdded) {

        this.id = id;
        this.fileName = fileName;
        this.filePath = filePath;
        this.mimeType = mimeType;
        this.fileSize = fileSize;
        this.subjectId = subjectId;
        this.dateAdded = dateAdded;
    }

    // ID
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // File Name
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    // File Path
    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    // MIME Type
    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    // File Size
    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    // Subject ID
    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    // Date Added
    public String getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(String dateAdded) {
        this.dateAdded = dateAdded;
    }
}
