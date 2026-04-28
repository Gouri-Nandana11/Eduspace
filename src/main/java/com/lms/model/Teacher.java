package com.lms.model;

import java.util.ArrayList;
import java.util.List;

public class Teacher {
    private int id;
    private String name;
    private String subject;
    private String email;
    private String avatarInitials;
    private List<String> notes = new ArrayList<>();
    private List<TeacherFile> files = new ArrayList<>();

    public Teacher() {}

    public Teacher(int id, String name, String subject, String email) {
        this.id             = id;
        this.name           = name;
        this.subject        = subject;
        this.email          = email;
        this.avatarInitials = buildInitials(name);
    }

    private String buildInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public void addNote(String note) {
        if (note != null && !note.isBlank()) {
            notes.add(note.trim());
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        this.avatarInitials = buildInitials(name);
    }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAvatarInitials() { return avatarInitials; }
    public void setAvatarInitials(String avatarInitials) { this.avatarInitials = avatarInitials; }

    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) { this.notes = notes; }

    public List<TeacherFile> getFiles() { return files; }
    public void setFiles(List<TeacherFile> files) { this.files = files; }
}
