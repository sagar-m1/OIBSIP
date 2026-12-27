package com.exampro.config;

import com.exampro.dao.ExamDAO;
import com.exampro.dao.QuestionDAO;
import com.exampro.dao.UserDAO;
import com.exampro.model.Exam;
import com.exampro.model.Option;
import com.exampro.model.Question;
import com.exampro.model.User;
import com.exampro.util.PasswordUtil;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public final class DataSeeder {

    private DataSeeder() {
    }

    public static void seedIfNeeded() throws SQLException {
        UserDAO userDAO = new UserDAO();
        ExamDAO examDAO = new ExamDAO();
        QuestionDAO questionDAO = new QuestionDAO();

        User admin = userDAO.findByUsername("admin").orElse(null);
        if (admin == null) {
            admin = new User();
            admin.setFullName("System Administrator");
            admin.setEmail("admin@exampro.com");
            admin.setUsername("admin");
            admin.setPasswordHash(PasswordUtil.hashPassword("Admin@123"));
            admin.setPhone("+91-9876543210");
            admin.setRole(User.Role.ADMIN);
            admin.setActive(true);
            admin = userDAO.create(admin);
        }

        if (userDAO.findByUsername("student").isEmpty()) {
            User student = new User();
            student.setFullName("Aarav Sharma");
            student.setEmail("student@exampro.com");
            student.setUsername("student");
            student.setPasswordHash(PasswordUtil.hashPassword("Student@123"));
            student.setPhone("+91-9123456780");
            student.setRole(User.Role.STUDENT);
            student.setActive(true);
            userDAO.create(student);
        }

        if (examDAO.findAll().isEmpty()) {
            seedJavaExam(examDAO, questionDAO, admin.getId());
            seedSqlExam(examDAO, questionDAO, admin.getId());
        }
    }

    private static void seedJavaExam(ExamDAO examDAO, QuestionDAO questionDAO, Long adminId) throws SQLException {
        Exam exam = new Exam();
        exam.setTitle("Core Java & OOP Fundamentals");
        exam.setSubject("Java Programming");
        exam.setDescription("Comprehensive assessment covering Java 21 syntax, OOP principles, collections, exception handling, and memory management.");
        exam.setDurationMinutes(15);
        exam.setPassingMarks(10);
        exam.setMaxAttempts(3);
        exam.setStatus(Exam.Status.PUBLISHED);
        exam.setCreatedBy(adminId);
        exam = examDAO.create(exam);

        addQuestion(questionDAO, exam.getId(), 1, 2,
                "Which keyword is used in Java to prevent a class from being subclassed?",
                "Declaring a class as final prevents any other class from extending it.",
                "static", "final", "abstract", "sealed", 1);

        addQuestion(questionDAO, exam.getId(), 2, 2,
                "What is the default value of a local primitive int variable inside a Java method?",
                "Local variables in Java are not given default values and must be explicitly initialized before use.",
                "0", "null", "Undefined (must be initialized before use)", "-1", 2);

        addQuestion(questionDAO, exam.getId(), 3, 2,
                "Which collection interface guarantees no duplicate elements and does not guarantee insertion order in HashSet?",
                "Set guarantees uniqueness; HashSet uses a hash table and does not preserve insertion order.",
                "List", "Set", "Queue", "Deque", 1);

        addQuestion(questionDAO, exam.getId(), 4, 2,
                "In Java, which method signature is valid for method overriding?",
                "Overriding requires the exact same method name and parameter list with a compatible return type.",
                "Different parameter types, same name", "Same name, same parameter list, compatible return type",
                "Same name, different return type only", "Private method in subclass with same name", 1);

        addQuestion(questionDAO, exam.getId(), 5, 2,
                "Which block is guaranteed to execute whether an exception is thrown or not (unless the JVM exits)?",
                "The finally block executes after try/catch regardless of whether an exception occurred.",
                "catch", "throw", "finally", "throws", 2);

        addQuestion(questionDAO, exam.getId(), 6, 2,
                "Which Java feature introduced in Java 16+ provides a concise way to declare immutable data carrier classes?",
                "Java records automatically generate constructor, accessors, equals, hashCode, and toString.",
                "enum", "record", "interface", "var", 1);

        addQuestion(questionDAO, exam.getId(), 7, 2,
                "What does the 'synchronized' keyword ensure when applied to a Java method?",
                "It acquires the object's intrinsic lock (monitor) so only one thread executes it at a time.",
                "Faster execution on multi-core CPUs", "Mutual exclusion across threads",
                "Automatic garbage collection", "Compile-time immutability", 1);

        addQuestion(questionDAO, exam.getId(), 8, 2,
                "Which stream operation is a terminal operation in the Java Stream API?",
                "collect() triggers stream evaluation and produces a result; map, filter, and sorted are intermediate.",
                "filter()", "map()", "collect()", "sorted()", 2);

        addQuestion(questionDAO, exam.getId(), 9, 2,
                "What is the time complexity of looking up a key in a HashMap in the average case?",
                "HashMap provides O(1) average-case time complexity for get() and put() operations.",
                "O(1)", "O(log n)", "O(n)", "O(n log n)", 0);

        addQuestion(questionDAO, exam.getId(), 10, 2,
                "Which Swing thread should all GUI creation and updates be executed on?",
                "Swing components are not thread-safe and must be accessed on the Event Dispatch Thread (EDT).",
                "Main Thread", "Garbage Collector Thread", "Event Dispatch Thread (EDT)", "Timer Daemon Thread", 2);
    }

    private static void seedSqlExam(ExamDAO examDAO, QuestionDAO questionDAO, Long adminId) throws SQLException {
        Exam exam = new Exam();
        exam.setTitle("MySQL 8 & JDBC Mastery");
        exam.setSubject("Database Management");
        exam.setDescription("Evaluate your understanding of relational database design, SQL joins, ACID transactions, and secure JDBC programming.");
        exam.setDurationMinutes(10);
        exam.setPassingMarks(8);
        exam.setMaxAttempts(3);
        exam.setStatus(Exam.Status.PUBLISHED);
        exam.setCreatedBy(adminId);
        exam = examDAO.create(exam);

        addQuestion(questionDAO, exam.getId(), 1, 2,
                "Which JDBC interface should be used to prevent SQL injection when executing parameterized queries?",
                "PreparedStatement pre-compiles SQL and binds parameters safely, preventing SQL injection.",
                "Statement", "PreparedStatement", "ResultSet", "DatabaseMetaData", 1);

        addQuestion(questionDAO, exam.getId(), 2, 2,
                "Which SQL constraint uniquely identifies each record in a database table and cannot be NULL?",
                "A PRIMARY KEY enforces both uniqueness and NOT NULL.",
                "FOREIGN KEY", "CHECK", "PRIMARY KEY", "DEFAULT", 2);

        addQuestion(questionDAO, exam.getId(), 3, 2,
                "Which JOIN returns all rows from the left table and matched rows from the right table?",
                "LEFT JOIN (or LEFT OUTER JOIN) preserves all rows from the left table.",
                "INNER JOIN", "LEFT JOIN", "RIGHT JOIN", "CROSS JOIN", 1);

        addQuestion(questionDAO, exam.getId(), 4, 2,
                "In JDBC, what must be called on Connection before executing multiple statements as a single atomic transaction?",
                "Setting autoCommit to false groups subsequent statements until commit() or rollback() is called.",
                "conn.setReadOnly(true)", "conn.setAutoCommit(false)", "conn.close()", "conn.createStatement()", 1);

        addQuestion(questionDAO, exam.getId(), 5, 2,
                "Which SQL clause is used to filter aggregated groups created by GROUP BY?",
                "WHERE filters individual rows before grouping; HAVING filters groups after aggregation.",
                "WHERE", "ORDER BY", "HAVING", "DISTINCT", 2);

        addQuestion(questionDAO, exam.getId(), 6, 2,
                "What does the 'A' in ACID properties stand for?",
                "Atomicity guarantees that a transaction is treated as a single indivisible unit.",
                "Availability", "Atomicity", "Authorization", "Aggregation", 1);

        addQuestion(questionDAO, exam.getId(), 7, 2,
                "Which MySQL storage engine supports ACID transactions and foreign key constraints?",
                "InnoDB is the default transactional storage engine in MySQL 8.",
                "MyISAM", "MEMORY", "InnoDB", "CSV", 2);

        addQuestion(questionDAO, exam.getId(), 8, 2,
                "Which HTTP/security best practice applies to storing user passwords in a MySQL database?",
                "Passwords must always be salted and hashed with a strong adaptive algorithm such as BCrypt.",
                "Store as plain VARCHAR", "Encrypt with Base64", "Hash with adaptive salted BCrypt", "Hash with unsalted MD5", 2);
    }

    private static void addQuestion(QuestionDAO questionDAO, Long examId, int orderIndex, int marks,
                                    String text, String explanation,
                                    String optA, String optB, String optC, String optD,
                                    int correctIndex) throws SQLException {
        Question q = new Question();
        q.setExamId(examId);
        q.setOrderIndex(orderIndex);
        q.setMarks(marks);
        q.setQuestionText(text);
        q.setExplanation(explanation);

        List<Option> options = Arrays.asList(
                new Option("A", optA, correctIndex == 0),
                new Option("B", optB, correctIndex == 1),
                new Option("C", optC, correctIndex == 2),
                new Option("D", optD, correctIndex == 3)
        );
        q.setOptions(options);
        questionDAO.createQuestionWithOptions(q);
    }
}
