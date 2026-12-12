package lab8;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

@Entity
@Table(name = "lecturers")
public class Lecturer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    private String expertise;

    private String email;

    // Inverse side: the foreign key lives in courses.lecturer_id.
    @OneToMany(mappedBy = "lecturer")
    @OrderBy("code")
    private List<Course> courses = new ArrayList<>();

    protected Lecturer() {
        // Required by Hibernate
    }

    public Lecturer(String firstName, String lastName, String expertise, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.expertise = expertise;
        this.email = email;
    }

    public String getFullName() { return firstName + " " + lastName; }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getExpertise() { return expertise; }
    public String getEmail() { return email; }
    public List<Course> getCourses() { return courses; }
}
