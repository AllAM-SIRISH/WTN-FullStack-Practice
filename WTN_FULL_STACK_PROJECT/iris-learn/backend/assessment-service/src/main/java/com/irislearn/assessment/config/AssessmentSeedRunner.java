package com.irislearn.assessment.config;

import com.irislearn.assessment.entity.Assignment;
import com.irislearn.assessment.entity.Quiz;
import com.irislearn.assessment.entity.QuizQuestion;
import com.irislearn.assessment.repository.AssignmentRepository;
import com.irislearn.assessment.repository.QuizRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AssessmentSeedRunner implements CommandLineRunner {

    private final AssignmentRepository assignRepo;
    private final QuizRepository quizRepo;

    public AssessmentSeedRunner(AssignmentRepository assignRepo, QuizRepository quizRepo) {
        this.assignRepo = assignRepo;
        this.quizRepo = quizRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAssignments();
        seedQuizzesAndQuestionBank();
    }

    private void seedAssignments() {
        Set<String> existingTitles = assignRepo.findByCourseIdOrderByCreatedAtAsc(1L)
                .stream().map(Assignment::getTitle).collect(Collectors.toSet());

        String[][] assignments = {
            {"OOP Student Management CLI",
             "Design Student and CourseRegistry classes demonstrating encapsulation, inheritance, polymorphism, and HashMap storage. Submit your Java source files or PDF report.",
             "100", "30", "true"},
            {"Variables, Type Casting & Grade Calculator",
             "Write a Java 21 program that reads marks for 5 subjects, computes the average using double, casts to int, and assigns a letter grade using a modern switch expression.",
             "50", "14", "true"},
            {"Loops, Prime Numbers & Fibonacci Analyzer",
             "Build a console utility using for, while, and do-while loops to print N Fibonacci numbers, test primality efficiently, and print a pyramid pattern.",
             "50", "21", "true"},
            {"Polymorphic Notification Dispatch System",
             "Create a NotificationSender interface with EmailSender, SmsSender, and InAppSender implementations. Demonstrate dynamic method dispatch and unit test each sender.",
             "75", "28", "true"},
            {"Exception-Safe File Parser & Collections Report",
             "Use try-with-resources to read a CSV of student grades, throw a custom InvalidScoreException on bad rows, deduplicate entries with HashSet, and sort top scorers with Comparator.",
             "100", "35", "true"}
        };

        // Ensure all existing assignments for Course 1 are marked required for strict completion
        for (Assignment existing : assignRepo.findByCourseIdOrderByCreatedAtAsc(1L)) {
            if (!existing.isRequired()) {
                existing.setRequired(true);
                assignRepo.save(existing);
            }
        }

        for (String[] aData : assignments) {
            if (existingTitles.contains(aData[0])) continue;
            Assignment a = new Assignment();
            a.setCourseId(1L);
            a.setInstructorId(2L);
            a.setTitle(aData[0]);
            a.setDescription(aData[1]);
            a.setMaxMarks(Integer.parseInt(aData[2]));
            a.setDeadline(Instant.now().plus(Integer.parseInt(aData[3]), ChronoUnit.DAYS));
            a.setAllowedFileTypes("pdf,zip,java,txt,doc,docx");
            a.setRequired(Boolean.parseBoolean(aData[4]));
            assignRepo.save(a);
        }
    }

    private void seedQuizzesAndQuestionBank() {
        String[][][] moduleBanks = {
            // Module 1: Intro to Java
            {
                {"Which component executes compiled Java bytecode?", "JDK", "JVM", "javac", "Maven", "B"},
                {"Which file extension is produced after compiling a Java source file?", ".java", ".class", ".jar", ".exe", "B"},
                {"Which JDK tool compiles .java source files into bytecode?", "java", "javac", "javadoc", "jdb", "B"},
                {"What does WORA stand for in Java?", "Write Once, Run Anywhere", "Write Often, Read Always", "Wrap Objects, Reuse All", "Work On Runtime APIs", "A"},
                {"Which method is the standard entry point of a Java application?", "start()", "run()", "main(String[] args)", "init()", "C"},
                {"Which component contains both the JVM and development tools like javac?", "JRE", "JDK", "JIT", "JVM", "B"}
            },
            // Module 2: Variables & Data Types
            {
                {"Which primitive type stores a 64-bit signed integer in Java?", "int", "short", "long", "double", "C"},
                {"What is the default value of a boolean instance field?", "true", "false", "null", "0", "B"},
                {"Which primitive type stores a single 16-bit Unicode character?", "byte", "char", "String", "short", "B"},
                {"Which conversion requires an explicit cast in Java?", "int to long", "int to double", "double to int", "byte to int", "C"},
                {"Which keyword makes a local variable immutable after assignment?", "static", "const", "final", "readonly", "C"},
                {"Which feature allows compile-time local variable type inference in Java?", "auto", "let", "var", "dynamic", "C"}
            },
            // Module 3: Conditionals
            {
                {"Which operator compares two String objects by their text content?", "==", "!=", ".equals()", "instanceof", "C"},
                {"Which arrow syntax avoids fall-through in modern Java switch expressions?", "case 1 =>", "case 1 ->", "case 1 ::", "case 1 :=", "B"},
                {"Which logical operator performs short-circuit AND?", "&", "&&", "|", "||", "B"},
                {"What does the expression (a > b ? a : b) represent?", "Bitwise operator", "Ternary operator", "Cast expression", "Lambda expression", "B"},
                {"Which keyword handles the unmatched branch of a switch statement?", "else", "other", "default", "otherwise", "C"},
                {"Which boolean expression evaluates to true if x is between 1 and 10 inclusive?", "x >= 1 && x <= 10", "x >= 1 || x <= 10", "1 < x < 10", "x > 1 && x < 10", "A"}
            },
            // Module 4: Loops
            {
                {"Which loop is guaranteed to execute its body at least once?", "for", "while", "do-while", "for-each", "C"},
                {"Which statement immediately terminates the innermost enclosing loop?", "stop", "exit", "break", "continue", "C"},
                {"Which statement skips the rest of the current iteration and continues the loop?", "skip", "next", "break", "continue", "D"},
                {"Which loop syntax is ideal for traversing every item in an ArrayList cleanly?", "Enhanced for-each", "switch loop", "try loop", "if loop", "A"},
                {"What happens in for(;;) with no break statement inside?", "Compile error", "Runs once", "Infinite loop", "Skipped", "C"},
                {"What is the time complexity of two nested loops each running n times?", "O(1)", "O(n)", "O(n log n)", "O(n^2)", "D"}
            },
            // Module 5: OOP Pillars
            {
                {"Which OOP pillar hides internal state behind public methods?", "Inheritance", "Encapsulation", "Overloading", "Casting", "B"},
                {"Which OOP principle focuses on exposing essential behavior while hiding details?", "Abstraction", "Serialization", "Recursion", "Threading", "A"},
                {"What relationship does Inheritance primarily represent?", "HAS-A", "USES-A", "IS-A", "PART-OF", "C"},
                {"What relationship does Composition primarily represent?", "IS-A", "HAS-A", "EXTENDS-A", "IMPLEMENTS-A", "B"},
                {"Which pillar allows one interface reference to invoke different implementations?", "Polymorphism", "Encapsulation", "Compilation", "Package", "A"},
                {"Which access modifier restricts visibility strictly to the declaring class?", "public", "protected", "private", "default", "C"}
            },
            // Module 6: Classes & Objects
            {
                {"Which keyword creates a new object instance on the heap?", "create", "alloc", "new", "make", "C"},
                {"Which keyword refers to the current object instance inside a method?", "self", "this", "super", "current", "B"},
                {"Which modifier makes a field or method belong to the class rather than instances?", "final", "abstract", "static", "volatile", "C"},
                {"What must a constructor match exactly?", "Package name", "Class name", "Return type", "Main method", "B"},
                {"What is the visibility of a member with no explicit access modifier?", "private", "package-private", "protected", "public", "B"},
                {"Which method is called automatically when converting an object to a String?", "asText()", "toString()", "print()", "format()", "B"}
            },
            // Module 7: Inheritance
            {
                {"Which keyword inherits from a Java superclass?", "implements", "inherits", "extends", "super", "C"},
                {"How many superclasses can a Java class directly extend?", "One", "Two", "Unlimited", "Zero", "A"},
                {"Which call invokes a parent class constructor from a subclass?", "this()", "parent()", "super()", "base()", "C"},
                {"Which annotation verifies that a subclass method actually overrides a superclass method?", "@Replace", "@Override", "@Overload", "@Inherited", "B"},
                {"Which class is the implicit root of every Java class hierarchy?", "System", "Runtime", "Object", "Class", "C"},
                {"Which keyword prevents a class from being subclassed?", "static", "private", "sealed", "final", "D"}
            },
            // Module 8: Polymorphism & Interfaces
            {
                {"When is method overloading resolved in Java?", "Runtime", "Compile time", "Garbage collection", "Deployment", "B"},
                {"When is dynamic method dispatch (overriding) resolved?", "Compile time", "Class loading", "Runtime", "Parsing", "C"},
                {"Which keyword is used by a class to implement an interface?", "extends", "implements", "uses", "imports", "B"},
                {"Can a single Java class implement multiple interfaces?", "No", "Only two", "Yes", "Only abstract ones", "C"},
                {"Can an abstract class be instantiated directly with 'new'?", "Yes", "No", "Only in main()", "Only with static", "B"},
                {"What type of methods in an interface can provide a body since Java 8?", "private constructors", "default and static", "final constructors", "protected fields", "B"}
            },
            // Module 9: Exception Handling
            {
                {"Which block executes regardless of whether an exception was thrown?", "try", "catch", "finally", "throws", "C"},
                {"Which statement automatically closes AutoCloseable resources?", "try-with-resources", "switch-block", "do-while", "synchronized", "A"},
                {"Which class is the superclass of all exceptions and errors in Java?", "Exception", "Error", "Throwable", "RuntimeException", "C"},
                {"Which type of exception must be handled or declared in the method signature?", "Unchecked exception", "Checked exception", "Logic bug", "Syntax error", "B"},
                {"Which keyword explicitly raises an exception object at runtime?", "throws", "throw", "raise", "catch", "B"},
                {"NullPointerException is an example of which category?", "Checked exception", "Unchecked RuntimeException", "Compile error", "JVM Error", "B"}
            },
            // Module 10: Java Collections
            {
                {"Which Java collection enforces unique elements with no duplicates?", "ArrayList", "LinkedList", "HashSet", "Vector", "C"},
                {"Which Map implementation offers O(1) average-time lookup without guaranteed ordering?", "TreeMap", "HashMap", "PriorityQueue", "ArrayList", "B"},
                {"Which List implementation provides O(1) random access by index?", "LinkedList", "HashSet", "ArrayList", "TreeSet", "C"},
                {"Which Set implementation maintains elements in sorted natural order?", "HashSet", "TreeSet", "ArrayList", "Stack", "B"},
                {"What do Java Generics (like List<String>) provide?", "Runtime type erasure only", "Compile-time type safety", "Faster CPU clock", "Automatic SQL mapping", "B"},
                {"Which Stream operation selects only elements matching a predicate?", "map()", "filter()", "reduce()", "collect()", "B"}
            }
        };

        String[] moduleTitles = {
            "Module 01 Quiz: Introduction to Java",
            "Module 02 Quiz: Variables & Data Types",
            "Module 03 Quiz: Conditional Statements",
            "Module 04 Quiz: Loops & Iteration",
            "Module 05 Quiz: OOP Principles",
            "Module 06 Quiz: Classes & Objects",
            "Module 07 Quiz: Inheritance",
            "Module 08 Quiz: Polymorphism & Interfaces",
            "Module 09 Quiz: Exception Handling",
            "Module 10 Quiz: Java Collections"
        };

        List<Quiz> existingQuizzes = quizRepo.findByCourseIdOrderByIdAsc(1L);
        Set<String> existingTitles = existingQuizzes.stream().map(Quiz::getTitle).collect(Collectors.toSet());

        // Upgrade or create the Final Exam with the full 60-question bank (serves 10 randomized Qs per retake!)
        Quiz finalExam = existingQuizzes.stream()
                .filter(q -> q.getTitle().contains("Final Quiz"))
                .findFirst()
                .orElse(null);

        if (finalExam == null) {
            finalExam = new Quiz();
            finalExam.setCourseId(1L);
            finalExam.setInstructorId(2L);
            finalExam.setTitle("Java Programming Fundamentals Final Quiz");
            finalExam.setDescription("60-question randomized bank. Each attempt draws a fresh set of questions with shuffled options. Tab-switching is monitored (3 warnings = auto-submit).");
            finalExam.setDurationMinutes(15);
            finalExam.setPassingPercentage(60);
            finalExam.setRequired(true);
            finalExam = quizRepo.save(finalExam);
        }

        if (finalExam.getQuestions().size() < 60) {
            Set<String> existingTexts = finalExam.getQuestions().stream()
                    .map(QuizQuestion::getQuestionText).collect(Collectors.toSet());
            int order = finalExam.getQuestions().size() + 1;
            for (String[][] bank : moduleBanks) {
                for (String[] row : bank) {
                    if (existingTexts.contains(row[0])) continue;
                    QuizQuestion qq = new QuizQuestion();
                    qq.setQuiz(finalExam);
                    qq.setQuestionText(row[0]);
                    qq.setOptionA(row[1]);
                    qq.setOptionB(row[2]);
                    qq.setOptionC(row[3]);
                    qq.setOptionD(row[4]);
                    qq.setCorrectOption(row[5]);
                    qq.setMarks(2);
                    qq.setOrderIndex(order++);
                    finalExam.getQuestions().add(qq);
                }
            }
            finalExam.setDescription("60-question randomized bank. Each attempt draws a fresh set of questions with shuffled options. Tab-switching is monitored (3 warnings = auto-submit).");
            quizRepo.save(finalExam);
        }

        // Ensure ALL quizzes (Final Exam + 10 Module Quizzes) are required for strict course completion
        for (Quiz eq : existingQuizzes) {
            if (!eq.isRequired()) {
                eq.setRequired(true);
                quizRepo.save(eq);
            }
        }

        // Seed 10 Module Quizzes (6 unique questions each, shuffled on every retake)
        for (int i = 0; i < moduleBanks.length; i++) {
            if (existingTitles.contains(moduleTitles[i])) continue;
            Quiz mq = new Quiz();
            mq.setCourseId(1L);
            mq.setInstructorId(2L);
            mq.setTitle(moduleTitles[i]);
            mq.setDescription("Required topic quiz with shuffled questions and options on every attempt. Tab-switching is monitored.");
            mq.setDurationMinutes(8);
            mq.setPassingPercentage(60);
            mq.setRequired(true);
            int order = 1;
            for (String[] row : moduleBanks[i]) {
                QuizQuestion qq = new QuizQuestion();
                qq.setQuiz(mq);
                qq.setQuestionText(row[0]);
                qq.setOptionA(row[1]);
                qq.setOptionB(row[2]);
                qq.setOptionC(row[3]);
                qq.setOptionD(row[4]);
                qq.setCorrectOption(row[5]);
                qq.setMarks(2);
                qq.setOrderIndex(order++);
                mq.getQuestions().add(qq);
            }
            quizRepo.save(mq);
        }
    }
}
