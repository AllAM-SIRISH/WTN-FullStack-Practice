package com.iriscampus.student;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoData implements CommandLineRunner {
    private final StudentRepository repository;
    public DemoData(StudentRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            Student a = new Student();
            a.setName("Ananya Rao"); a.setRollNumber("KL2027CS101");
            a.setEmail("ananya@example.com"); a.setDepartment("Computer Science");
            a.setYear(4); a.setPhone("9876543210");
            repository.save(a);

            Student b = new Student();
            b.setName("Rahul Varma"); b.setRollNumber("KL2027CS102");
            b.setEmail("rahul@example.com"); b.setDepartment("Information Technology");
            b.setYear(4); b.setPhone("9876501234");
            repository.save(b);
        }
    }
}
