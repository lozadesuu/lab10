package university;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class Lecturer extends ResearchAssociate {
    private final Set<Course> courses = new LinkedHashSet<>();

    Lecturer(int ssNo, String name, String email, String fieldOfStudy, Institute institute, Course firstCourse) {
        super(ssNo, name, email, fieldOfStudy, institute);
        courses.add(Objects.requireNonNull(firstCourse));
    }

    void addCourse(Course course) {
        if (!courses.add(course)) {
            throw new IllegalArgumentException("Курс уже закреплён за преподавателем.");
        }
    }

    public List<Course> getCourses() { return List.copyOf(courses); }
}
