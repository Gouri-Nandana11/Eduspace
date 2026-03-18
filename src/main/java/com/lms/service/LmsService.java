package com.lms.service;

import com.lms.model.Announcement;
import com.lms.model.ClassRoom;
import com.lms.model.Student;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * LmsService
 * All data lives in plain ArrayLists — zero database dependency.
 */
@Service
public class LmsService {

    // ── In-memory stores ──────────────────────────────────────────────────────
    private final List<Student>      students      = new ArrayList<>();
    private final List<Announcement> announcements = new ArrayList<>();
    private final List<ClassRoom>    classRooms    = new ArrayList<>();

    private final AtomicInteger studentIdCounter = new AtomicInteger(6);

    public LmsService() {
        seedStudents();
        seedAnnouncements();
        seedClassRooms();
    }

    // ── Seeds ─────────────────────────────────────────────────────────────────

    private void seedStudents() {
        students.add(new Student(1, "Alex Johnson",   "Advanced Mathematics", "alex@student.edu"));
        students.add(new Student(2, "Jordan Lee",     "Physics: Mechanics",   "jordan@student.edu"));
        students.add(new Student(3, "Maria Santos",   "World Literature",     "maria@student.edu"));
        students.add(new Student(4, "Ravi Patel",     "Computer Science",     "ravi@student.edu"));
        students.add(new Student(5, "Emma Thompson",  "Biology: Cell Biology","emma@student.edu"));
    }

    private void seedAnnouncements() {
        announcements.add(new Announcement(1,
            "Advanced Mathematics", "Dr. Sarah Mitchell",
            "Reminder: Chapter 7 test is this Friday. Please review integration by parts and substitution methods. Office hours extended to 5 PM on Thursday.",
            "Mar 14, 2026", "#1565C0"));

        announcements.add(new Announcement(2,
            "Advanced Mathematics", "Dr. Sarah Mitchell",
            "Problem Set 6 has been posted under Classwork. Due date is March 18. Show all working for full marks!",
            "Mar 10, 2026", "#1565C0"));

        announcements.add(new Announcement(3,
            "Physics: Mechanics", "Prof. James Okafor",
            "Lab report on projectile motion is due next Monday. Include error analysis in your conclusion. Template is in the shared folder.",
            "Mar 15, 2026", "#2E7D32"));

        announcements.add(new Announcement(4,
            "World Literature", "Ms. Priya Nair",
            "We start our Magical Realism unit next week. Please read the first 3 chapters of 'One Hundred Years of Solitude' before Tuesday.",
            "Mar 13, 2026", "#6A1B9A"));

        announcements.add(new Announcement(5,
            "Computer Science", "Mr. Kevin Park",
            "Assignment 2 on sorting algorithms is now live. Implement Bubble Sort, Merge Sort, and Quick Sort in Java. Due March 20.",
            "Mar 12, 2026", "#BF360C"));
    }

    private void seedClassRooms() {
        classRooms.add(new ClassRoom(1, "Advanced Mathematics",  "Dr. Sarah Mitchell",   "Section A · Grade 11", "MAT-7X2K", "📐", "#1565C0", 28));
        classRooms.add(new ClassRoom(2, "Physics: Mechanics",    "Prof. James Okafor",   "Section B · Grade 11", "PHY-9M3L", "⚛️",  "#2E7D32", 24));
        classRooms.add(new ClassRoom(3, "World Literature",      "Ms. Priya Nair",       "Section C · Grade 11", "LIT-4R8W", "📚", "#6A1B9A", 22));
        classRooms.add(new ClassRoom(4, "Computer Science",      "Mr. Kevin Park",       "Section A · Grade 11", "CS-2T5Y",  "💻", "#BF360C", 30));
        classRooms.add(new ClassRoom(5, "Biology: Cell Biology", "Dr. Fatima Al-Rashid", "Section D · Grade 11", "BIO-6P1N", "🔬", "#00695C", 26));
    }

    // ── Student Operations ────────────────────────────────────────────────────

    public List<Student> getAllStudents() { return new ArrayList<>(students); }

    public Optional<Student> getStudentById(int id) {
        return students.stream().filter(s -> s.getId() == id).findFirst();
    }

    public Student addStudent(Student s) {
        s.setId(studentIdCounter.getAndIncrement());
        if (s.getAvatarInitials() == null || s.getAvatarInitials().isBlank()) {
            String[] parts = s.getName().trim().split("\\s+");
            String initials = parts.length == 1
                ? parts[0].substring(0, 1).toUpperCase()
                : (parts[0].substring(0,1) + parts[parts.length-1].substring(0,1)).toUpperCase();
            s.setAvatarInitials(initials);
        }
        students.add(s);
        return s;
    }

    public boolean deleteStudent(int id) {
        return students.removeIf(s -> s.getId() == id);
    }

    // ── Announcement Operations ───────────────────────────────────────────────

    public List<Announcement> getAllAnnouncements() { return new ArrayList<>(announcements); }

    // ── ClassRoom Operations ──────────────────────────────────────────────────

    public List<ClassRoom> getAllClasses() { return new ArrayList<>(classRooms); }

    public ClassRoom joinClassByCode(String code) {
        for (ClassRoom c : classRooms) {
            if (c.getClassCode().equalsIgnoreCase(code.trim())) {
                c.setTotalStudents(c.getTotalStudents() + 1);
                c.setJoined(true);
                return c;
            }
        }
        return null;
    }
}
