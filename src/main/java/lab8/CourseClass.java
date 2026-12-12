package lab8;

import java.time.LocalDateTime;
import javax.persistence.*;

/** A single class meeting of a course. Named CourseClass because Class is taken by java.lang. */
@Entity
@Table(name = "classes")
public class CourseClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    @Column(name = "duration_hours")
    private int durationHours;

    // Each class belongs to exactly one course.
    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    private String room;

    protected CourseClass() {
        // Required by Hibernate
    }

    public CourseClass(LocalDateTime dateTime, int durationHours, Course course, String room) {
        this.dateTime = dateTime;
        this.durationHours = durationHours;
        this.course = course;
        this.room = room;
        course.getClasses().add(this);
    }

    public int getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public int getDurationHours() { return durationHours; }
    public Course getCourse() { return course; }
    public String getRoom() { return room; }
}
