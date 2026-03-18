package com.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LmsApplication.class, args);
        System.out.println("\n==========================================");
        System.out.println("  ✅  EduSpace LMS Started!");
        System.out.println("  🌐  http://localhost:8080");
        System.out.println("==========================================\n");
    }
}
