package com.example.studentnotesapp.models;

/**
 * Category model for organizing notes
 */
public class Category {
    private String name;
    private int noteCount;

    public Category() {
    }

    public Category(String name, int noteCount) {
        this.name = name;
        this.noteCount = noteCount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getNoteCount() {
        return noteCount;
    }

    public void setNoteCount(int noteCount) {
        this.noteCount = noteCount;
    }
}
