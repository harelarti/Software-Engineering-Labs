package lab8;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private int code;

    private int credits;

    // Each course has exactly one responsible lecturer.
    @ManyToOne(optional = false)
    @JoinColumn(name = "lecturer_id")
    private Lecturer lecturer;

    @ManyToMany(mappedBy = "courses")
    @OrderBy("studentNumber")
    private List<Student> students = new ArrayList<>();

    @OneToMany(mappedBy = "course")
    @OrderBy("dateTime")
    private List<CourseClass> classes = new ArrayList<>();

    protected Course() {
        // Required by Hibernate
    }

    public Course(String name, int code, int credits, Lecturer lecturer) {
        this.name = name;
        this.code = code;
        this.credits = credits;
        this.lecturer = lecturer;
        lecturer.getCourses().add(this);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getCode() { return code; }
    public int getCredits() { return credits; }
    public Lecturer getLecturer() { return lecturer; }
    public List<Student> getStudents() { return students; }
    public List<CourseClass> getClasses() { return classes; }
}
