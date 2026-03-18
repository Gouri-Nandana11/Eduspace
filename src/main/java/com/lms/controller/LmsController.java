package com.lms.controller;

import com.lms.model.ClassRoom;
import com.lms.model.Student;
import com.lms.service.LmsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
        model.addAttribute("students",      lmsService.getAllStudents());
        model.addAttribute("announcements", lmsService.getAllAnnouncements());
        model.addAttribute("classes",       lmsService.getAllClasses());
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
        return "announcements";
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
}
