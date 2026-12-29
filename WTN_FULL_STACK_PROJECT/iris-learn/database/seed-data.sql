-- =============================================================================
-- Iris Learn LMS - Sample Seed Data (Java Programming Fundamentals)
-- Note: Passwords for demo accounts are bootstrapped securely via BCrypt in
-- AuthService's startup initializer rather than plaintext SQL.
-- =============================================================================

USE iris_course_db;

INSERT IGNORE INTO course_categories (id, name, slug, description) VALUES
(1, 'Programming', 'programming', 'Core programming languages and software engineering fundamentals'),
(2, 'Web Development', 'web-development', 'Frontend, backend, and full-stack web engineering'),
(3, 'Databases', 'databases', 'Relational databases, SQL, and data modeling'),
(4, 'Cloud & DevOps', 'cloud-devops', 'Microservices, Docker, Kafka, and deployment automation');

INSERT IGNORE INTO courses (
    id, title, slug, subtitle, description, learning_objectives,
    category, level, duration_hours, thumbnail_url,
    instructor_id, instructor_name, status, is_free, price, passing_percentage,
    average_rating, rating_count, published_at
) VALUES (
    1,
    'Java Programming Fundamentals',
    'java-programming-fundamentals',
    'Master Java 21 from variables and loops to OOP, exceptions, and collections',
    'A comprehensive, industry-aligned course covering core Java syntax, control structures, object-oriented design principles, exception handling, and the Java Collections Framework with hands-on assignments and assessments.',
    '1. Write, compile, and execute Java 21 programs.\n2. Apply variables, data types, conditionals, and loops.\n3. Design robust classes using OOP, inheritance, and polymorphism.\n4. Handle runtime errors cleanly with Java exceptions.\n5. Build data-driven programs using ArrayList, HashSet, and HashMap.',
    'Programming',
    'BEGINNER',
    24,
    'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800&q=80',
    2,
    'Dr. Aarav Sharma',
    'PUBLISHED',
    TRUE,
    0.00,
    60,
    4.80,
    1,
    NOW()
);

INSERT IGNORE INTO course_modules (id, course_id, title, description, order_index) VALUES
(1, 1, 'Introduction to Java', 'JVM architecture, JDK setup, and your first Java program', 1),
(2, 1, 'Java Variables and Data Types', 'Primitives, reference types, type casting, and operators', 2),
(3, 1, 'Conditional Statements', 'if-else ladders, switch expressions, and ternary logic', 3),
(4, 1, 'Loops', 'for, while, do-while, enhanced for-each, break, and continue', 4),
(5, 1, 'Object-Oriented Programming', 'Four pillars of OOP: encapsulation, abstraction, inheritance, polymorphism', 5),
(6, 1, 'Classes and Objects', 'Constructors, this keyword, static members, and access modifiers', 6),
(7, 1, 'Inheritance', 'extends keyword, super keyword, method overriding, and Object class', 7),
(8, 1, 'Polymorphism', 'Compile-time overloading, runtime dynamic dispatch, and interfaces', 8),
(9, 1, 'Exception Handling', 'try-catch-finally, checked vs unchecked exceptions, custom exceptions', 9),
(10, 1, 'Java Collections', 'List, Set, Map, generics, iteration, and sorting with Comparator', 10);

INSERT IGNORE INTO lessons (id, course_id, module_id, title, description, lesson_type, duration_mins, order_index, mandatory) VALUES
(1, 1, 1, 'JDK, JRE, JVM & Hello World', 'Understand how Java achieves Write Once, Run Anywhere.', 'VIDEO', 15, 1, TRUE),
(2, 1, 2, 'Primitive Types & Type Casting', 'Master byte, short, int, long, float, double, char, boolean.', 'PDF', 20, 1, TRUE),
(3, 1, 3, 'Decision Making with if-else & switch', 'Write clean branching logic using modern switch expressions.', 'VIDEO', 18, 1, TRUE),
(4, 1, 4, 'Mastering Loops & Nested Iteration', 'Build pattern printers and array traversals with loops.', 'VIDEO', 22, 1, TRUE),
(5, 1, 5, 'Core OOP Concepts Explained', 'Map real-world domains into software objects cleanly.', 'PDF', 20, 1, TRUE),
(6, 1, 6, 'Building Classes, Constructors & Methods', 'Encapsulate state with private fields and public APIs.', 'VIDEO', 25, 1, TRUE),
(7, 1, 7, 'Class Hierarchies & Method Overriding', 'Reuse code safely with extends and super.', 'VIDEO', 20, 1, TRUE),
(8, 1, 8, 'Interfaces, Abstract Classes & Polymorphism', 'Write extensible APIs using dynamic method dispatch.', 'VIDEO', 24, 1, TRUE),
(9, 1, 9, 'Robust Error Handling in Java', 'Use try-with-resources and custom domain exceptions.', 'PDF', 18, 1, TRUE),
(10, 1, 10, 'Lists, Sets, Maps & Streams Intro', 'Choose the right collection for every problem.', 'VIDEO', 28, 1, TRUE);

USE iris_assessment_db;

INSERT IGNORE INTO assignments (id, course_id, instructor_id, title, description, deadline, max_marks, allowed_file_types, required) VALUES
(1, 1, 2, 'OOP Student Management CLI', 'Design a Student and CourseRegistry class demonstrating encapsulation, inheritance, and HashMap storage. Submit your Java source files or PDF report.', DATE_ADD(NOW(), INTERVAL 30 DAY), 100, 'pdf,zip,java,txt', TRUE);

INSERT IGNORE INTO quizzes (id, course_id, instructor_id, title, description, duration_minutes, passing_percentage, required, published) VALUES
(1, 1, 2, 'Java Programming Fundamentals Final Quiz', 'Assess your mastery of Java syntax, OOP pillars, exception handling, and collections.', 15, 60, TRUE, TRUE);

INSERT IGNORE INTO quiz_questions (id, quiz_id, question_text, option_a, option_b, option_c, option_d, correct_option, marks, order_index) VALUES
(1, 1, 'Which component executes compiled Java bytecode?', 'JDK', 'JVM', 'Javac', 'Maven', 'B', 2, 1),
(2, 1, 'Which primitive data type stores a 64-bit integer in Java?', 'int', 'short', 'long', 'double', 'C', 2, 2),
(3, 1, 'Which OOP principle hides internal state behind public methods?', 'Inheritance', 'Encapsulation', 'Overloading', 'Serialization', 'B', 2, 3),
(4, 1, 'Which keyword is used in Java to inherit from a superclass?', 'implements', 'inherits', 'extends', 'super', 'C', 2, 4),
(5, 1, 'Which collection guarantees unique elements and no duplicates?', 'ArrayList', 'LinkedList', 'HashSet', 'Vector', 'C', 2, 5);
