# Hibernate/JPA Mapping Guide

This Spring Boot project demonstrates common Hibernate/JPA entity relationships. It is a learning example rather than a web application: the executable examples run from the `CommandLineRunner` bean in [`AdvancedjpaApplication`](src/main/java/com/example/advancedjpa/AdvancedjpaApplication.java).

The project uses:

- Java 17
- Spring Boot 4.2.1
- Spring Data JPA / Hibernate
- MySQL
- Maven

## Project structure

| Area | Purpose |
| --- | --- |
| `entity` | JPA entity classes and relationship mappings |
| `dao/AppDAO.java` | DAO interface exposed to application code |
| `dao/AppDAOImpl.java` | DAO implementation using `EntityManager` |
| `AdvancedjpaApplication.java` | Command-line examples for creating, reading, updating, and deleting entities |
| `application.properties` | MySQL connection and Hibernate logging settings |

## Database setup

The example currently points to the MySQL database `hb-05-many-to-many`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hb-05-many-to-many
spring.datasource.username=springstudent
spring.datasource.password=springstudent
```

Create the database and a matching MySQL user before starting the application. The same file also contains commented database names for earlier mapping stages:

- `hb-01-one-to-one-uni`
- `hb-04-one-to-many-uni`
- `hb-05-many-to-many`

Hibernate SQL and JDBC parameter binding are enabled in the logging configuration, which makes it easier to see which SQL statements each mapping operation generates.

## Running the examples

Run the application with Maven:

```bash
./mvnw spring-boot:run
```

Each example method in `AdvancedjpaApplication` is normally guarded by a comment. Choose one by uncommenting its call in `commandLineRunner` and commenting the current active call:

```java
@Bean
public CommandLineRunner commandLineRunner(AppDAO appDAO) {
    return runner -> {
        // createInstructor(appDAO);
        // findInstructor(appDAO);
        deleteStudent(appDAO);
    };
}
```

Run only the example you want to test. Some methods rely on existing sample IDs, so inspect or seed the database before changing the ID values.

# Mapping guide

## Entity basics

Every mapped class uses `@Entity` and `@Table`. For example, [`Instructor`](src/main/java/com/example/advancedjpa/entity/Instructor.java) maps to the `instructor` table.

Important annotations:

- `@Id` marks the primary key.
- `@GeneratedValue(strategy = GenerationType.IDENTITY)` delegates ID generation to MySQL's auto-increment column.
- `@Column(name = "...")` maps a Java field to a database column.
- `@Table(name = "...")` maps a Java class to a database table.

The no-argument constructors required by JPA are included in each entity.

## 1. One-to-one: `Instructor` and `InstructorDetail`

The [`Instructor`](src/main/java/com/example/advancedjpa/entity/Instructor.java) side owns the relationship:

```java
@OneToOne(cascade = CascadeType.ALL)
@JoinColumn(name = "instructor_detail_id")
private InstructorDetail instructorDetail;
```

This creates a foreign key in `instructor` named `instructor_detail_id`. The `InstructorDetail` side is inverse:

```java
@OneToOne(mappedBy = "instructorDetail", cascade = ...)
private Instructor instructor;
```

`mappedBy = "instructorDetail"` means `InstructorDetail` does not own or create the foreign key. It is linked to the field of the same name on `Instructor`.

Key behaviors:

- `CascadeType.ALL` on `Instructor` propagates operations such as persist and remove to `InstructorDetail`.
- `InstructorDetail` does not include `CascadeType.REMOVE`, so deleting it directly requires explicitly removing the relationship first.
- `deleteInstructorDetailById` clears `instructorDetail` from the owning entity before removing the detail.
- Saving an instructor with a detail is sufficient because persistence cascades from `Instructor`.

For a read example, use `findInstructorDetailById`; for a write example, use `createInstructor`.

## 2. One-to-many: `Instructor` and `Course`

[`Instructor`](src/main/java/com/example/advancedjpa/entity/Instructor.java) contains many courses, while [`Course`](src/main/java/com/example/advancedjpa/entity/Course.java) contains one instructor:

```java
// Instructor
@OneToMany(mappedBy = "instructor", ...)
private List<Course> courses;

// Course
@ManyToOne(...)
@JoinColumn(name = "instructor_id")
private Instructor instructor;
```

`Course` owns the relationship because its table contains `instructor_id`. `mappedBy = "instructor"` on `Instructor` makes it the inverse collection side.

Use both sides of the Java relationship helper method:

```java
public void add(Course course) {
    if (courses == null) {
        courses = new ArrayList<>();
    }
    courses.add(course);
    course.setInstructor(this);
}
```

The helper keeps `instructor.getCourses()` and `course.getInstructor()` consistent in memory.

The one-to-many cascade does not include remove:

```java
cascade = { PERSIST, MERGE, DETACH, REFRESH }
```

This means:

- Removing an instructor does not automatically remove its courses.
- The application deliberately sets each course's instructor to `null` before deleting an instructor.
- This prevents the courses from being deleted or leaving an invalid relationship.

The `courses` collection is eager in `Instructor`. It is also possible to fetch it with a JPQL join-fetch query:

```java
select i from Instructor i
join fetch i.courses
join fetch i.instructorDetail
where i.id = :data
```

`JOIN FETCH` loads related data in a single query and avoids lazy-loading work when the collection is needed immediately.

## 3. One-to-many/uni-directional-style: `Course` and `Review`

Reviews are modeled as a one-to-many collection on [`Course`](src/main/java/com/example/advancedjpa/entity/Course.java):

```java
@OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
@JoinColumn(name = "course_id")
private List<Review> reviews;
```

No `mappedBy` is used here. The foreign key `course_id` is stored in the `review` table and managed by the course-to-reviews mapping. This is a commonly used unidirectional one-to-many mapping.

[`Review`](src/main/java/com/example/advancedjpa/entity/Review.java) can retain a `@ManyToOne` field, but this mapping does not make the bidirectional collection side the owner.

Key behaviors:

- Reviews default to lazy loading.
- `CascadeType.ALL` causes saving and deleting a course to propagate to reviews.
- `createCourseAndReviews` adds reviews to a course and persists the course.
- `deleteCourseAndReviews` removes the course and cascades to its reviews.
- Use `findCourseAndReviewsByCourseId` with `JOIN FETCH` to load reviews without a lazy-loading issue.

## 4. Many-to-many: `Course` and `Student`

[`Course`](src/main/java/com/example/advancedjpa/entity/Course.java) owns the many-to-many mapping:

```java
@ManyToMany(fetch = FetchType.LAZY, cascade = ...)
@JoinTable(
    name = "course_student",
    joinColumns = @JoinColumn(name = "course_id"),
    inverseJoinColumns = @JoinColumn(name = "student_id")
)
private List<Student> students;
```

[`Student`](src/main/java/com/example/advancedjpa/entity/Student.java) is the inverse side:

```java
@ManyToMany(..., mappedBy = "students")
private List<Course> courses;
```

The join table `course_student` contains the primary keys of both entities:

| Column | References |
| --- | --- |
| `course_id` | `course.id` |
| `student_id` | `student.id` |

Rules for this mapping:

- `Course.students` owns the join-table relationship.
- `Student.courses` uses `mappedBy` and must not configure `@JoinTable`.
- Changes to the relationship must be made through the owning side.
- PERSIST and MERGE are cascaded, but REMOVE is not, so deleting a join-table row does not delete a course or student.
- Both collections use lazy loading.

The helper in `Student` keeps both Java collections synchronized:

```java
student.addCourse(course);
```

The helper:

1. Adds the course to `student.courses`.
2. Calls `course.addStudent(student)`.
3. Adds the student to `course.students`.

Only the owning side (`Course.students`) is responsible for updating the join table.

# Fetching strategies

## Lazy loading

Lazy loading returns a proxy or fetches the collection only when the collection is accessed. This is the default for collections and is used by:

- `Course.reviews`
- `Course.students`
- `Student.courses`

Lazy loading is useful for performance, but the persistence context must be open when the collection is accessed. DAO methods such as `findCourseAndReviewsByCourseId` use `JOIN FETCH` so the collection is already loaded.

## Eager loading

`Instructor.courses` uses `FetchType.EAGER`, so Hibernate attempts to load the courses whenever an instructor is loaded. Eager loading is simple but can:

- Retrieve more data than needed.
- Add extra SQL queries.
- Introduce Cartesian or duplicate-row problems when combined with other collections.

Use eager loading sparingly. `findInstructorByIdJoinFetch` demonstrates an explicit eager fetch for a query.

# Cascade types

Cascade types describe whether an operation on one entity should continue to associated entities.

| Cascade | Meaning |
| --- | --- |
| `PERSIST` | Persisting the owner persists associated new entities |
| `MERGE` | Merging the owner merges associated entities |
| `REMOVE` | Removing the owner removes associated entities |
| `REFRESH` | Refreshing the owner refreshes associated entities |
| `DETACH` | Detaching the owner detaches associated entities |
| `ALL` | Applies PERSIST, MERGE, REMOVE, REFRESH, and DETACH |

Cascade is not the same as Java collection synchronization, and it is not the same as deleting join-table links. Review the cascade list for each relationship before removing or updating entities.

# DAO and transaction behavior

The application uses JPA's `EntityManager` directly instead of Spring Data repository interfaces.

`AppDAOImpl` is declared as a `@Repository`, and methods that change data are marked `@Transactional`:

- `save`
- `update`
- `deleteInstructorById`
- `deleteInstructorDetailById`
- `deleteCourseById`
- `deleteStudentById`

Read operations are not explicitly transactional. `EntityManager.find` and a single `createQuery(...).getResultList()` can execute within the DAO call.

The command-line examples demonstrate:

| Operation | Example |
| --- | --- |
| Create instructor/detail | `createInstructor` |
| Create instructor/courses | `createInstructorWithCourses` |
| Read with join fetch | `findInstructorWithCoursesJoinFetch` |
| Update entity | `updateInstructor`, `updateCourse` |
| Delete owner safely | `deleteInstructorById` |
| Create course/reviews | `createCourseAndReviews` |
| Create course/students | `createCourseAndStudents` |
| Read many-to-many data | `findCourseAndStudents`, `findStudentAndCourses` |
| Add a relationship | `addMoreCoursesForStudent` |
| Delete join-table owner | `deleteStudent` |

# Relationship ownership checklist

When adding or changing a JPA relationship, ask:

1. **Who owns the foreign key or join table?**
2. **Should the relationship be bidirectional or unidirectional?**
3. **Is fetching lazy or eager?**
4. **Which cascade operations are needed?**
5. **Are both Java sides synchronized?**
6. **Will a delete remove only the relationship or also the associated entity?**

For the mappings in this project:

- `Instructor -> InstructorDetail`: the instructor side owns `instructor_detail_id`.
- `Course -> Instructor`: the course side owns `instructor_id`.
- `Course -> Review`: the course side uses `course_id` in the review table.
- `Course <-> Student`: `Course` owns the `course_student` join table.

# Common errors and tips

## LazyInitializationException

This occurs when a lazy collection is accessed after the persistence context closes. Initialize it in a transactional method or use `JOIN FETCH`.

## Unsaved transient instance

This occurs when an associated entity is persisted or merged but is not in a valid cascade state. Add the appropriate `PERSIST` or `MERGE` cascade, or explicitly save the entity.

## Relationship not written to the database

For bidirectional relationships, updating only the inverse collection may not change the foreign key or join table. Update the owning side:

- Set `course.instructor` for a course/instructor relationship.
- Add the student to `course.students` for a course/student relationship.

## Deletes failing or unexpectedly removing data

Check cascade and relationship ownership before calling `remove`:

- Removing an instructor requires courses to be detached by setting `course.instructor = null`.
- Removing a student requires removing it from each course's `students` collection to clean the join table.
- Removing a course with reviews relies on `CascadeType.ALL`.

## Duplicate entity instances

Join fetch queries can return duplicate root rows when a collection contains multiple items. JPA/Hibernate implementations often need to deduplicate collection results using one-to-many mapping semantics or a `DISTINCT` query. Prefer focused queries if duplicate collection loading becomes a problem.
