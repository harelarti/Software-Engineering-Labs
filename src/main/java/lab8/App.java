package lab8;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class App {
    // Kept in a field so the logger (and its level) is not garbage collected.
    private static final Logger HIBERNATE_LOG = Logger.getLogger("org.hibernate");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {
        HIBERNATE_LOG.setLevel(Level.SEVERE); // Hide Hibernate's startup INFO/WARN lines.
        try (SessionFactory factory = buildSessionFactory(connectionSettings());
             Session session = factory.openSession()) {
            seed(session);
            session.clear(); // Read everything back from the database, not from memory.
            System.out.print(report(session));
        } catch (Exception e) {
            Throwable cause = e;
            while (cause.getCause() != null) cause = cause.getCause();
            System.err.println("Unable to complete the course report: " + cause.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /** hibernate.properties holds the defaults; the given settings override them. */
    static SessionFactory buildSessionFactory(Properties settings) {
        return new Configuration()
                .addProperties(settings)
                .addAnnotatedClass(Lecturer.class)
                .addAnnotatedClass(Course.class)
                .addAnnotatedClass(Student.class)
                .addAnnotatedClass(CourseClass.class)
                .buildSessionFactory();
    }

    /**
     * Lets every user connect with their own MySQL account: MYSQL_URL, MYSQL_USER and
     * MYSQL_PASSWORD override hibernate.properties. Without MYSQL_PASSWORD the password
     * is asked for on the console.
     */
    static Properties connectionSettings() throws IOException {
        Properties settings = new Properties();
        String url = System.getenv("MYSQL_URL");
        String user = System.getenv("MYSQL_USER");
        String password = System.getenv("MYSQL_PASSWORD");
        if (url != null) settings.setProperty("hibernate.connection.url", url);
        if (user != null) settings.setProperty("hibernate.connection.username", user);
        if (password == null) password = System.getProperty("hibernate.connection.password");
        if (password == null) password = askPassword(user == null ? "root" : user);
        if (password != null) settings.setProperty("hibernate.connection.password", password);
        return settings;
    }

    private static String askPassword(String user) throws IOException {
        String prompt = "MySQL password for user '" + user + "': ";
        Console console = System.console();
        if (console != null) {
            char[] typed = console.readPassword(prompt);
            return typed == null ? null : new String(typed);
        }
        System.out.print(prompt); // IDE consoles have no System.console(), so the input is visible.
        System.out.flush();
        return new BufferedReader(new InputStreamReader(System.in)).readLine();
    }

    /**
     * Saves 3 lecturers, 4 courses, 8 students and 12 classes in one transaction.
     * Only populate an empty database. Later runs report the data already stored.
     */
    static void seed(Session session) {
        Transaction tx = session.beginTransaction();
        try {
            for (Class<?> entity : List.of(Lecturer.class, Course.class, Student.class, CourseClass.class)) {
                if (!session.createQuery("from " + entity.getSimpleName(), entity)
                        .setMaxResults(1).list().isEmpty()) {
                    tx.commit();
                    return;
                }
            }
            Lecturer cohen = new Lecturer("Dana", "Cohen", "Software Engineering", "dana.cohen@uni.ac.il");
            Lecturer levi = new Lecturer("Avi", "Levi", "Databases", "avi.levi@uni.ac.il");
            Lecturer mizrahi = new Lecturer("Noa", "Mizrahi", "Algorithms", "noa.mizrahi@uni.ac.il");
            for (Lecturer lecturer : List.of(cohen, levi, mizrahi)) session.persist(lecturer);

            Course se = new Course("Software Engineering", 20331, 4, cohen);
            Course oop = new Course("Object Oriented Programming", 20312, 3, cohen);
            Course db = new Course("Databases", 20341, 4, levi);
            Course algo = new Course("Algorithms", 20322, 5, mizrahi);
            List<Course> courses = List.of(se, oop, db, algo);
            for (Course course : courses) session.persist(course);
            session.flush();

            String[] rooms = {"Building 1 - Room 101", "Building 2 - Room 204", "Building 3 - Room 12", "Library Hall"};
            LocalDateTime semesterStart = LocalDateTime.of(2026, 3, 1, 9, 0);
            for (int c = 0; c < courses.size(); c++) {
                for (int week = 0; week < 3; week++) {
                    LocalDateTime when = semesterStart.plusDays(c).plusWeeks(week).plusHours(c % 2 * 3);
                    session.persist(new CourseClass(when, 2 + c % 2, courses.get(c), rooms[c]));
                }
            }
            session.flush();

            Object[][] students = {
                    {1001, "Yael", "Ben David", se, db},
                    {1002, "Omer", "Shapiro", se, oop, algo},
                    {1003, "Maya", "Katz", db, algo},
                    {1004, "Itai", "Friedman", se, oop},
                    {1005, "Shira", "Peretz", oop, db, algo},
                    {1006, "Noam", "Biton", se, algo},
                    {1007, "Tamar", "Azoulay", oop, db},
                    {1008, "Eden", "Golan", se, db, algo},
            };
            for (Object[] row : students) {
                String first = (String) row[1];
                String last = (String) row[2];
                String email = (first + "." + last).toLowerCase().replace(' ', '_') + "@post.uni.ac.il";
                Student student = new Student((Integer) row[0], first, last, email);
                for (int i = 3; i < row.length; i++) student.enroll((Course) row[i]);
                session.persist(student);
            }
            session.flush();
            tx.commit();
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }
    }

    /** Generic version of the handout's getAllCars: returns every row of an entity, by id. */
    static <T> List<T> getAll(Session session, Class<T> type) {
        CriteriaBuilder builder = session.getCriteriaBuilder();
        CriteriaQuery<T> query = builder.createQuery(type);
        Root<T> root = query.from(type);
        query.select(root).orderBy(builder.asc(root.get("id")));
        return session.createQuery(query).getResultList();
    }

    /** The four printouts the lab asks for. */
    static String report(Session session) {
        StringBuilder out = new StringBuilder();

        out.append("=== Courses ===\n");
        for (Course c : getAll(session, Course.class)) {
            out.append(String.format("Id: %d, Name: %s, Code: %d, Credits: %d, Lecturer: %s%n",
                    c.getId(), c.getName(), c.getCode(), c.getCredits(), c.getLecturer().getFullName()));
        }

        out.append("\n=== Students ===\n");
        for (Student s : getAll(session, Student.class)) {
            String courses = s.getCourses().stream().map(Course::getName).collect(Collectors.joining(", "));
            out.append(String.format("Id: %d, Student number: %d, First name: %s, Last name: %s, Email: %s%n",
                    s.getId(), s.getStudentNumber(), s.getFirstName(), s.getLastName(), s.getEmail()));
            out.append("    Courses: ").append(courses).append('\n');
        }

        out.append("\n=== Classes by course ===\n");
        for (Course c : getAll(session, Course.class)) {
            out.append(c.getName()).append(" (").append(c.getCode()).append("):\n");
            for (CourseClass k : c.getClasses()) {
                out.append(String.format("    Id: %d, Date: %s, Time: %s, Duration: %d hours, Room: %s%n",
                        k.getId(), k.getDateTime().format(DATE), k.getDateTime().format(TIME),
                        k.getDurationHours(), k.getRoom()));
            }
        }

        out.append("\n=== Lecturers ===\n");
        for (Lecturer l : getAll(session, Lecturer.class)) {
            out.append(String.format("Id: %d, First name: %s, Last name: %s, Expertise: %s, Email: %s, Courses: %d%n",
                    l.getId(), l.getFirstName(), l.getLastName(), l.getExpertise(), l.getEmail(),
                    l.getCourses().size()));
        }
        return out.toString();
    }
}
