package com.lms.model;

public class ClassRoom {
    private int    id;
    private String name;
    private String teacher;
    private String section;
    private String classCode;
    private String emoji;
    private String colorHex;
    private int    totalStudents;
    private boolean joined;
    private boolean hasTeacherNote;

    public ClassRoom() {}

    public ClassRoom(int id, String name, String teacher, String section,
                     String classCode, String emoji, String colorHex, int totalStudents) {
        this.id            = id;
        this.name          = name;
        this.teacher       = teacher;
        this.section       = section;
        this.classCode     = classCode;
        this.emoji         = emoji;
        this.colorHex      = colorHex;
        this.totalStudents = totalStudents;
        this.joined        = false;
    }

    public int     getId()                         { return id; }
    public void    setId(int id)                   { this.id = id; }
    public String  getName()                       { return name; }
    public void    setName(String n)               { this.name = n; }
    public String  getTeacher()                    { return teacher; }
    public void    setTeacher(String t)            { this.teacher = t; }
    public String  getSection()                    { return section; }
    public void    setSection(String s)            { this.section = s; }
    public String  getClassCode()                  { return classCode; }
    public void    setClassCode(String c)          { this.classCode = c; }
    public String  getEmoji()                      { return emoji; }
    public void    setEmoji(String e)              { this.emoji = e; }
    public String  getColorHex()                   { return colorHex; }
    public void    setColorHex(String c)           { this.colorHex = c; }
    public int     getTotalStudents()              { return totalStudents; }
    public void    setTotalStudents(int n)         { this.totalStudents = n; }
    public boolean isJoined()                      { return joined; }
    public void    setJoined(boolean j)            { this.joined = j; }
    public boolean isHasTeacherNote()              { return hasTeacherNote; }
    public void    setHasTeacherNote(boolean h)    { this.hasTeacherNote = h; }
}
