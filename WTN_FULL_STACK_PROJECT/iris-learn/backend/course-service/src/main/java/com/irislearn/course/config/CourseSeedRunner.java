package com.irislearn.course.config;

import com.irislearn.course.entity.*;
import com.irislearn.course.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Component
public class CourseSeedRunner implements CommandLineRunner {

    private final CourseCategoryRepository categoryRepo;
    private final CourseRepository courseRepo;

    public CourseSeedRunner(CourseCategoryRepository categoryRepo, CourseRepository courseRepo) {
        this.categoryRepo = categoryRepo; this.courseRepo = courseRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categoryRepo.count() == 0) {
            categoryRepo.saveAll(List.of(
                    new CourseCategory("Programming", "programming", "Core programming languages and software engineering"),
                    new CourseCategory("Web Development", "web-development", "Full-stack React, Spring Boot, and REST APIs"),
                    new CourseCategory("Databases", "databases", "SQL, MySQL 8, indexing, and schema modeling"),
                    new CourseCategory("Cloud & DevOps", "cloud-devops", "Docker, Kafka, microservices, and CI/CD")
            ));
        }

        if (courseRepo.count() == 0) {
            Course java = new Course();
            java.setTitle("Java Programming Fundamentals");
            java.setSlug("java-programming-fundamentals");
            java.setSubtitle("Master Java 21 from variables and loops to OOP, exceptions, and collections");
            java.setDescription("A complete, hands-on Java Programming course designed for aspiring software engineers. " +
                    "Learn syntax, control flow, object-oriented design, exception handling, and the Java Collections Framework.");
            java.setLearningObjectives("Write clean Java 21 code; Apply OOP principles; Handle exceptions safely; Use Lists, Sets, and Maps effectively.");
            java.setCategory("Programming");
            java.setLevel("BEGINNER");
            java.setDurationHours(24);
            java.setThumbnailUrl("https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800&q=80");
            java.setInstructorId(2L);
            java.setInstructorName("Dr. Aarav Sharma");
            java.setStatus("PUBLISHED");
            java.setFree(true);
            java.setPrice(BigDecimal.ZERO);
            java.setPassingPercentage(60);
            java.setPublishedAt(Instant.now());
            java = courseRepo.save(java);

            String[][] modules = {
                    {"Introduction to Java", "JVM architecture, JDK setup, and Hello World", "JDK, JRE, JVM & Hello World", "VIDEO", "15"},
                    {"Java Variables and Data Types", "Primitive types, reference types, and type casting", "Primitive Types & Operators", "PDF", "20"},
                    {"Conditional Statements", "if-else ladders, switch expressions, and ternary logic", "Branching with if-else & switch", "VIDEO", "18"},
                    {"Loops", "for, while, do-while, enhanced for-each loops", "Mastering Loops & Iteration", "VIDEO", "22"},
                    {"Object-Oriented Programming", "Four pillars of OOP in real-world software design", "Core OOP Principles Explained", "PDF", "20"},
                    {"Classes and Objects", "Constructors, this keyword, static members, encapsulation", "Building Classes & Objects", "VIDEO", "25"},
                    {"Inheritance", "extends, super, method overriding, and Object class", "Class Hierarchies & Overriding", "VIDEO", "20"},
                    {"Polymorphism", "Method overloading, dynamic dispatch, interfaces", "Interfaces & Dynamic Dispatch", "VIDEO", "24"},
                    {"Exception Handling", "try-catch-finally, checked vs unchecked, custom exceptions", "Robust Error Handling in Java", "PDF", "18"},
                    {"Java Collections", "ArrayList, HashSet, HashMap, generics, and sorting", "Lists, Sets & Maps in Action", "VIDEO", "28"}
            };

            for (int i = 0; i < modules.length; i++) {
                CourseModule m = new CourseModule();
                m.setCourse(java);
                m.setTitle(modules[i][0]);
                m.setDescription(modules[i][1]);
                m.setOrderIndex(i + 1);
                Lesson l = new Lesson();
                l.setCourseId(java.getId());
                l.setModule(m);
                l.setTitle(modules[i][2]);
                l.setDescription(modules[i][1]);
                l.setLessonType(modules[i][3]);
                l.setDurationMins(Integer.parseInt(modules[i][4]));
                l.setOrderIndex(1);
                l.setMandatory(true);
                m.getLessons().add(l);
                java.getModules().add(m);
            }
            courseRepo.save(java);
        }
    }
}
