package lab8;

import static org.junit.Assert.*;

import java.util.List;
import java.util.Properties;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.Test;

/** Runs the real seed and report against an in-memory H2 database in MySQL mode. */
public class AppTest {

    private final String dbName = java.util.UUID.randomUUID().toString();

    private Properties h2() {
        Properties p = new Properties();
        p.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        p.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        // DB_CLOSE_DELAY keeps the database between factories, like a real server between runs.
        p.setProperty("hibernate.connection.url", "jdbc:h2:mem:" + dbName + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        p.setProperty("hibernate.connection.username", "sa");
        p.setProperty("hibernate.connection.password", "");
        return p;
    }

    /** One full program run: seed, then read back in a clean persistence context. */
    private void run(Check check) {
        try (SessionFactory factory = App.buildSessionFactory(h2());
             Session session = factory.openSession()) {
            App.seed(session);
            session.clear();
            check.on(session);
        }
    }

    private interface Check { void on(Session session); }

    @Test
    public void seedCreatesRequiredDataAndRelations() {
        run(session -> {
            List<Course> courses = App.getAll(session, Course.class);
            List<Student> students = App.getAll(session, Student.class);
            List<Lecturer> lecturers = App.getAll(session, Lecturer.class);
            assertEquals(4, courses.size());
            assertEquals(3, lecturers.size());
            assertEquals(8, students.size());
            assertEquals(12, App.getAll(session, CourseClass.class).size());

            for (Student s : students) assertTrue(s.getCourses().size() >= 2);
            for (Course c : courses) {
                assertNotNull(c.getLecturer());
                assertFalse(c.getStudents().isEmpty());
                assertTrue(c.getClasses().size() >= 2);
                for (Student s : c.getStudents()) assertTrue(s.getCourses().contains(c));
            }
            for (Lecturer l : lecturers) assertFalse(l.getCourses().isEmpty());
            assertEquals(4, lecturers.stream().mapToInt(l -> l.getCourses().size()).sum());
        });
    }

    @Test
    public void repeatedRunsDoNotDuplicateData() {
        run(session -> {
            session.beginTransaction();
            session.createQuery("update Course set credits = 6 where code = 20331").executeUpdate();
            session.getTransaction().commit();
        });
        run(session -> {
            assertEquals(6, App.getAll(session, Course.class).get(0).getCredits());
            assertEquals(8, App.getAll(session, Student.class).size());
            assertEquals(12, App.getAll(session, CourseClass.class).size());
        });
    }

    @Test
    public void reportPrintsAllFourLists() {
        run(session -> {
            String report = App.report(session);
            assertTrue(report.contains("=== Courses ==="));
            assertTrue(report.contains("Name: Databases, Code: 20341, Credits: 4, Lecturer: Avi Levi"));
            assertTrue(report.contains("Courses: Software Engineering, Databases"));
            assertTrue(report.contains("Date: 01/03/2026, Time: 09:00, Duration: 2 hours, Room: Building 1 - Room 101"));
            assertTrue(report.contains("Expertise: Software Engineering, Email: dana.cohen@uni.ac.il, Courses: 2"));
        });
    }
}
