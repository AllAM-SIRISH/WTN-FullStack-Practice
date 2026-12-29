import java.util.*;

/**
 * Sample Java 21 code for Iris Learn - "Java Programming Fundamentals"
 * Demonstrates Classes, Encapsulation, Inheritance, Polymorphism,
 * Exception Handling, and Java Collections (HashMap / ArrayList).
 */
public class StudentManagementDemo {

    static class Person {
        private final String name;
        public Person(String name) { this.name = name; }
        public String getName() { return name; }
        public String role() { return "Person"; }
    }

    static class Student extends Person {
        private final String id;
        private int score;

        public Student(String id, String name, int score) {
            super(name);
            if (score < 0 || score > 100) {
                throw new IllegalArgumentException("Score must be between 0 and 100");
            }
            this.id = id;
            this.score = score;
        }

        public String getId() { return id; }
        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }

        @Override
        public String role() { return "Student"; }

        @Override
        public String toString() {
            return String.format("%s [%s] (%s) - Score: %d", getName(), id, role(), score);
        }
    }

    public static void main(String[] args) {
        Map<String, Student> registry = new LinkedHashMap<>();
        registry.put("S101", new Student("S101", "Ananya Verma", 92));
        registry.put("S102", new Student("S102", "Rohan Kulkarni", 84));
        registry.put("S103", new Student("S103", "Priya Nair", 96));

        System.out.println("=== Iris Learn Student Registry ===");
        registry.values().forEach(System.out::println);

        double avg = registry.values().stream()
                .mapToInt(Student::getScore)
                .average()
                .orElse(0.0);
        System.out.printf("Average Score: %.2f%n", avg);
    }
}
