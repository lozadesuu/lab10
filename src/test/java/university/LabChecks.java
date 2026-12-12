package university;

public final class LabChecks {
    public static void main(String[] args) {
        require(Runtime.version().feature() == 21, "JVM version");
        University university = University.sample();
        require(university.employeeCount() == 2, "initial employee count");

        rejects(() -> university.registerResearchAssociate(2001, "Ирина Орлова", "orlov@example.test", "UML", "BAD"));
        require(university.employeeCount() == 2, "failed registration did not count");
        rejects(() -> university.findResearchAssociate(2001));

        ResearchAssociate researcher = university.registerResearchAssociate(
                2001, "Ирина Орлова", "orlova@example.test", "UML", "CS");
        require(university.employeeCount() == 3, "successful registration count");
        require(university.findResearchAssociate(2001) == researcher, "lookup");
        require(researcher.getInstitutes().size() == 1, "initial department");
        rejects(() -> university.registerResearchAssociate(2001, "Дубль", "dup@example.test", "UML", "MATH"));
        require(university.employeeCount() == 3, "duplicate registration did not count");

        university.attachInstitute(2001, "MATH");
        rejects(() -> university.attachInstitute(2001, "MATH"));
        rejects(() -> university.attachInstitute(2001, "BAD"));
        require(researcher.getInstitutes().size() == 2, "department changes were atomic");

        rejects(() -> university.recordParticipation(9999, "P-01", 10));
        rejects(() -> university.recordParticipation(2001, "BAD", 10));
        rejects(() -> university.recordParticipation(2001, "P-01", 0));
        require(researcher.getParticipations().isEmpty(), "invalid participation did not create an entry");
        university.recordParticipation(2001, "P-01", 18);
        university.recordParticipation(2001, "P-01", 20);
        rejects(() -> university.recordParticipation(2001, "P-01", -5));
        require(researcher.getParticipations().size() == 1 && researcher.getParticipations().get(0).getHours() == 20,
                "hours updated on the unique pair and survived rejection");

        Lecturer lecturer = (Lecturer) university.findResearchAssociate(1001);
        university.assignCourse(1001, 102);
        rejects(() -> university.assignCourse(1001, 102));
        rejects(() -> university.assignCourse(1001, 900));
        rejects(() -> university.assignCourse(2001, 102));
        require(lecturer.getCourses().size() == 2, "course assignment changes were atomic");
        rejects(() -> university.addCourse(new Course(102, "Дубль", 2)));
        require(lecturer.getCourses().stream().anyMatch(course -> course.getId() == 102 && course.getWeeklyHours() == 3),
                "unique ID retained the original course");

        System.out.println("Проверки пройдены. Java " + Runtime.version());
    }

    private static void rejects(Runnable command) {
        try {
            command.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected rejection");
    }

    private static void require(boolean passed, String check) {
        if (!passed) throw new AssertionError(check);
    }
}
