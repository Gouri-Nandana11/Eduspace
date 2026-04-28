package com.lms.model;

public class Announcement {
    private int    id;
    private String className;
    private String teacher;
    private String teacherInitials;
    private String message;
    private String date;
    private String colorHex;

    public Announcement() {}

    public Announcement(int id, String className, String teacher,
                         String message, String date, String colorHex) {
        this.id             = id;
        this.className      = className;
        this.teacher        = teacher;
        this.teacherInitials = buildInitials(teacher);
        this.message        = message;
        this.date           = date;
        this.colorHex       = colorHex;
    }

    private String buildInitials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] p = name.trim().split("\\s+");
        return (p.length == 1)
            ? p[0].substring(0, 1).toUpperCase()
            : (p[0].substring(0, 1) + p[p.length - 1].substring(0, 1)).toUpperCase();
    }

    public int    getId()                         { return id; }
    public void   setId(int id)                   { this.id = id; }
    public String getClassName()                  { return className; }
    public void   setClassName(String c)          { this.className = c; }
    public String getTeacher()                    { return teacher; }
    public void   setTeacher(String t)            { this.teacher = t; this.teacherInitials = buildInitials(t); }
    public String getTeacherInitials()            { return teacherInitials; }
    public void   setTeacherInitials(String t)    { this.teacherInitials = t; }
    public String getMessage()                    { return message; }
    public void   setMessage(String m)            { this.message = m; }
    public String getDate()                       { return date; }
    public void   setDate(String d)               { this.date = d; }
    public String getColorHex()                   { return colorHex; }
    public void   setColorHex(String c)           { this.colorHex = c; }
}
