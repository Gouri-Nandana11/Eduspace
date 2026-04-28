package com.lms.controller;

import com.lms.model.ClassRoom;
import com.lms.model.Student;
import com.lms.service.LmsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.lms.model.Teacher;
import com.lms.model.TeacherFile;
import com.lms.model.Announcement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
public class LmsController {

    private final LmsService lmsService;

    public LmsController(LmsService lmsService) {
        this.lmsService = lmsService;
    }

    // ── Redirect root → dashboard ─────────────────────────────────────────────
    @GetMapping("/")
    public String root() { return "redirect:/dashboard"; }

    // ── Dashboard ─────────────────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        java.util.List<ClassRoom> classes = lmsService.getAllClasses();
        // Check for teacher notes for each class
        for (ClassRoom cls : classes) {
            cls.setHasTeacherNote(lmsService.teacherHasNotes(cls.getTeacher()));
        }

        model.addAttribute("students",      lmsService.getAllStudents());
        model.addAttribute("announcements", lmsService.getAllAnnouncements());
        model.addAttribute("classes",       classes);
        model.addAttribute("newStudent",    new Student());
        return "dashboard";
    }

    // ── Students page ─────────────────────────────────────────────────────────
    @GetMapping("/students")
    public String studentsPage(Model model) {
        model.addAttribute("students",   lmsService.getAllStudents());
        model.addAttribute("newStudent", new Student());
        return "students";
    }

    @PostMapping("/students")
    public String addStudent(@ModelAttribute Student student,
                              RedirectAttributes ra) {
        if (student.getName() == null || student.getName().isBlank()) {
            ra.addFlashAttribute("error", "Student name is required.");
            return "redirect:/students";
        }
        if (student.getCourse() == null || student.getCourse().isBlank()) {
            ra.addFlashAttribute("error", "Course is required.");
            return "redirect:/students";
        }
        lmsService.addStudent(student);
        ra.addFlashAttribute("success", "Student \"" + student.getName() + "\" added successfully!");
        return "redirect:/students";
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable int id, RedirectAttributes ra) {
        boolean removed = lmsService.deleteStudent(id);
        if (removed) {
            ra.addFlashAttribute("success", "Student removed successfully.");
        } else {
            ra.addFlashAttribute("error", "Student not found.");
        }
        return "redirect:/students";
    }

    // ── Announcements page ────────────────────────────────────────────────────
    @GetMapping("/announcements")
    public String announcementsPage(Model model) {
        model.addAttribute("announcements", lmsService.getAllAnnouncements());
        model.addAttribute("newAnnouncement", new Announcement());
        model.addAttribute("classes", lmsService.getAllClasses());
        return "announcements";
    }

    @PostMapping("/announcements")
    public String addAnnouncement(@ModelAttribute Announcement announcement, RedirectAttributes ra) {
        if (announcement.getMessage() == null || announcement.getMessage().isBlank()) {
            ra.addFlashAttribute("error", "Message is required.");
            return "redirect:/announcements";
        }
        
        // Try to find the teacher and class name if only class is selected
        // In a real app, this would be more robust.
        lmsService.getAllClasses().stream()
                .filter(c -> c.getName().equals(announcement.getClassName()))
                .findFirst()
                .ifPresent(c -> {
                    announcement.setTeacher(c.getTeacher());
                    announcement.setColorHex(c.getColorHex());
                });

        lmsService.addAnnouncement(announcement);
        ra.addFlashAttribute("success", "Announcement posted successfully!");
        return "redirect:/announcements";
    }

    // ── Classes / Join page ───────────────────────────────────────────────────
    @GetMapping("/classes")
    public String classesPage(Model model) {
        model.addAttribute("classes", lmsService.getAllClasses());
        return "classes";
    }

    @PostMapping("/classes/join")
    public String joinClass(@RequestParam String classCode, RedirectAttributes ra) {
        ClassRoom joined = lmsService.joinClassByCode(classCode);
        if (joined != null) {
            ra.addFlashAttribute("success",
                "🎉 Successfully joined \"" + joined.getName() + "\"!");
        } else {
            ra.addFlashAttribute("error",
                "❌ No class found with code \"" + classCode + "\". Please check and try again.");
        }
        return "redirect:/classes";
    }

    // ── REST API endpoints (also available) ──────────────────────────────────
    @GetMapping("/api/students")
    @ResponseBody
    public java.util.List<Student> apiGetStudents() {
        return lmsService.getAllStudents();
    }

    @PostMapping("/api/students")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> apiAddStudent(@RequestBody Student s) {
        if (s.getName() == null || s.getName().isBlank())
            return org.springframework.http.ResponseEntity.badRequest().body("Name required");
        return org.springframework.http.ResponseEntity
            .status(org.springframework.http.HttpStatus.CREATED)
            .body(lmsService.addStudent(s));
    }

    @DeleteMapping("/api/students/{id}")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> apiDeleteStudent(@PathVariable int id) {
        return lmsService.deleteStudent(id)
            ? org.springframework.http.ResponseEntity.ok("Deleted")
            : org.springframework.http.ResponseEntity.notFound().build();
    }

    // ── Teacher Handlers ──────────────────────────────────────────────────────

    @GetMapping("/teachers")
    public String teachersPage(Model model) {
        model.addAttribute("teachers", lmsService.getAllTeachers());
        return "teachers";
    }

    @PostMapping("/teachers/{id}/notes")
    public String addTeacherNote(@PathVariable int id, @RequestParam String note, RedirectAttributes ra) {
        lmsService.addNoteToTeacher(id, note);
        ra.addFlashAttribute("success", "Note added successfully!");
        return "redirect:/teachers";
    }

    @PostMapping("/teachers/{id}/upload")
    public String uploadFile(@PathVariable int id, @RequestParam("file") MultipartFile file, RedirectAttributes ra) {
        if (file.isEmpty()) {
            ra.addFlashAttribute("error", "Please select a file to upload.");
            return "redirect:/teachers";
        }

        try {
            String fileName = file.getOriginalFilename();
            String extension = "";
            if (fileName != null && fileName.contains(".")) {
                extension = fileName.substring(fileName.lastIndexOf("."));
            }
            String storedName = UUID.randomUUID().toString() + extension;
            
            Path uploadPath = Paths.get("uploads/teachers");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path filePath = uploadPath.resolve(storedName);
            Files.copy(file.getInputStream(), filePath);

            TeacherFile teacherFile = new TeacherFile(
                fileName,
                "/uploads/teachers/" + storedName,
                file.getContentType(),
                file.getSize()
            );
            
            lmsService.addFileToTeacher(id, teacherFile);
            ra.addFlashAttribute("success", "File \"" + fileName + "\" uploaded successfully!");
            
        } catch (IOException e) {
            ra.addFlashAttribute("error", "Failed to upload file: " + e.getMessage());
        }

        return "redirect:/teachers";
    }
}
