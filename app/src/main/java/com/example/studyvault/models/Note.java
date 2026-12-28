
package com.example.studyvault.models;

public class Note {

    private int id;
    private String title;
    private int subjectId;
    private String content;

    public Note(int id, String title, int subjectId, String content) {
        this.id = id;
        this.title = title;
        this.subjectId = subjectId;
        this.content = content;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
