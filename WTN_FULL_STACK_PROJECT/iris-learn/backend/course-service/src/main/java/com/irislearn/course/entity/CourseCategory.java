package com.irislearn.course.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "course_categories")
public class CourseCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(length = 300)
    private String description;

    public CourseCategory() {}
    public CourseCategory(String name, String slug, String description) {
        this.name = name; this.slug = slug; this.description = description;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
    public String getDescription() { return description; }
}
