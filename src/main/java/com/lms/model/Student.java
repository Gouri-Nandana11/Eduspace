package com.lms.model;

public class Student {
    private int    id;
    private String name;
    private String course;
    private String email;
    private String avatarInitials;

    public Student() {}

    public Student(int id, String name, String course, String email) {
        this.id             = id;
        this.name           = name;
        this.course         = course;
        this.email          = email;
        this.avatarInitials = buildInitials(name);
    }

    private String buildInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    // Getters & Setters
    public int    getId()                      { return id; }
    public void   setId(int id)                { this.id = id; }
    public String getName()                    { return name; }
    public void   setName(String name)         { this.name = name; this.avatarInitials = buildInitials(name); }
    public String getCourse()                  { return course; }
    public void   setCourse(String course)     { this.course = course; }
    public String getEmail()                   { return email; }
    public void   setEmail(String email)       { this.email = email; }
    public String getAvatarInitials()          { return avatarInitials; }
    public void   setAvatarInitials(String a)  { this.avatarInitials = a; }
}
