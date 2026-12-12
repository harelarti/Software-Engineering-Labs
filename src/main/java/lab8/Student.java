package lab8;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "student_number", unique = true, nullable = false)
    private int studentNumber;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    private String email;

    // Owning side of the many-to-many relation: Hibernate fills the join table from this list.
    @ManyToMany
    @JoinTable(name = "student_courses",
            joinColumns = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"))
    @OrderBy("code")
    private List<Course> courses = new ArrayList<>();

    protected Student() {
        // Required by Hibernate
    }

    public Student(int studentNumber, String firstName, String lastName, String email) {
        this.studentNumber = studentNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    /** Registers the student and keeps both sides of the relation in sync. */
    public void enroll(Course course) {
        courses.add(course);
        course.getStudents().add(this);
    }

    public int getId() { return id; }
    public int getStudentNumber() { return studentNumber; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public List<Course> getCourses() { return courses; }
}
