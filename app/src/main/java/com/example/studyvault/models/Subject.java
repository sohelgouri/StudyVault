
package com.example.studyvault.models;

public class Subject {

    private int id;
    private String name;

    // Constructor
    public Subject(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Get ID
    public int getId() {
        return id;
    }

    // Set ID
    public void setId(int id) {
        this.id = id;
    }

    // Get Subject Name
    public String getName() {
        return name;
    }

    // Set Subject Name
    public void setName(String name) {
        this.name = name;
    }
}
