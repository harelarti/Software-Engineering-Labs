# Software Engineering - Lab 8

University course management database with Hibernate (JPA) and MySQL.
[REPORT.md](REPORT.md) contains the Hebrew explanation and run instructions.

| Class | Table | Fields and relations |
|-------|-------|----------------------|
| `Student` | `students` | id, student number, first/last name, email; many-to-many with `Course` through `student_courses` |
| `Lecturer` | `lecturers` | id, first/last name, expertise, email; one-to-many with `Course` |
| `Course` | `courses` | id, name, code, credits; many-to-one responsible `Lecturer` |
| `CourseClass` | `classes` | id, `LocalDateTime` date and time, duration in hours, room; many-to-one `Course` |
| `App` | - | builds the `SessionFactory`, saves the sample data, prints the four lists |

`App` saves 4 courses, 3 lecturers, 8 students and 12 classes in one transaction
(rolled back on error). Every student takes at least 2 courses and every course
has 3 classes. It then clears the session and prints, from the database, the
courses with their lecturer, the students with their courses, the classes of
each course, and the lecturers with their number of courses.

## Database settings

The defaults are in `src/main/resources/hibernate.properties`: MySQL on
`localhost:3306`, database `myFirstDataBase` (created if missing), user `root`.
`hbm2ddl.auto=update` creates missing tables. Use a dedicated, empty schema for the demo.
If any entity table contains rows, the program skips seeding and reports the stored data. Override the connection with
environment variables:

| Variable | Default |
|----------|---------|
| `MYSQL_URL` | `jdbc:mysql://localhost:3306/myFirstDataBase?createDatabaseIfNotExist=true&serverTimezone=UTC` |
| `MYSQL_USER` | `root` |
| `MYSQL_PASSWORD` | asked on the console when not set |

## Run

Requires JDK 17+ (built with Temurin 21) and a running MySQL 8 server.

```sh
mvn clean package
java -jar target/lab8-1.0.jar
```

The program asks for the MySQL password. To skip the prompt:

```sh
MYSQL_PASSWORD=secret java -jar target/lab8-1.0.jar
```

On Windows PowerShell: `$env:MYSQL_PASSWORD="secret"; java -jar target\lab8-1.0.jar`.

In IntelliJ, run `lab8.App` and type the password in the Run console, or set
`MYSQL_PASSWORD` under Environment variables in the run configuration.

The shaded JAR includes all dependencies and the `.java` source files.
`mvn test` checks the data and relations on an in-memory H2 database, so it does
not need MySQL.
