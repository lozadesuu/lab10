package university;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class University {
    private final List<Faculty> faculties;
    private final Map<String, Project> projects = new LinkedHashMap<>();
    private final Map<Integer, Course> courses = new LinkedHashMap<>();
    private final Map<Integer, ResearchAssociate> employees = new LinkedHashMap<>();

    private University(List<Faculty> faculties) {
        this.faculties = List.copyOf(faculties);
    }

    static University sample() {
        Institute cs = new Institute("CS", "Кафедра информационных систем", "Учебная ул., 1");
        Institute math = new Institute("MATH", "Кафедра прикладной математики", "Учебная ул., 3");
        Course modeling = new Course(101, "UML-моделирование", 4);
        Course statistics = new Course(102, "Прикладная статистика", 3);
        Lecturer anna = new Lecturer(1001, "Анна Белова", "belova@example.test", "Моделирование", cs, modeling);
        Lecturer pavel = new Lecturer(1002, "Павел Смирнов", "smirnov@example.test", "Статистика", math, statistics);

        University university = new University(List.of(
                new Faculty("Факультет информационных технологий", anna, List.of(cs)),
                new Faculty("Факультет математики", pavel, List.of(math))));
        university.addCourse(modeling);
        university.addCourse(statistics);
        university.employees.put(anna.getSsNo(), anna);
        university.employees.put(pavel.getSsNo(), pavel);
        Project archive = new Project("P-01", "Цифровой архив", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 5, 31));
        Project statisticsLab = new Project("P-02", "Учебная статистика", LocalDate.of(2026, 10, 1), LocalDate.of(2027, 6, 30));
        for (Project project : List.of(archive, statisticsLab)) {
            university.projects.put(project.getCode(), project);
        }
        university.recordParticipation(1001, "P-01", 24);
        university.recordParticipation(1002, "P-02", 16);
        return university;
    }

    public int employeeCount() {
        return employees.size();
    }

    public ResearchAssociate registerResearchAssociate(
            int ssNo, String name, String email, String fieldOfStudy, String instituteCode) {
        if (employees.containsKey(ssNo)) {
            throw new IllegalArgumentException("Социальный код " + ssNo + " уже зарегистрирован.");
        }
        Institute institute = requireInstitute(instituteCode);
        ResearchAssociate employee = new ResearchAssociate(ssNo, name, email, fieldOfStudy, institute);
        employees.put(ssNo, employee);
        return employee;
    }

    public void attachInstitute(int ssNo, String instituteCode) {
        findResearchAssociate(ssNo).addInstitute(requireInstitute(instituteCode));
    }

    public void recordParticipation(int ssNo, String projectCode, int hours) {
        ResearchAssociate employee = findResearchAssociate(ssNo);
        Project project = requireProject(projectCode);
        employee.putParticipation(project, hours);
    }

    public void assignCourse(int ssNo, int courseId) {
        ResearchAssociate employee = findResearchAssociate(ssNo);
        if (!(employee instanceof Lecturer lecturer)) {
            throw new IllegalArgumentException("Курс можно закрепить только за преподавателем.");
        }
        Course course = courses.get(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Неизвестный номер курса: " + courseId);
        }
        lecturer.addCourse(course);
    }

    public ResearchAssociate findResearchAssociate(int ssNo) {
        ResearchAssociate employee = employees.get(ssNo);
        if (employee == null) {
            throw new IllegalArgumentException("Неизвестный социальный код: " + ssNo);
        }
        return employee;
    }

    void addCourse(Course course) {
        if (courses.putIfAbsent(course.getId(), course) != null) {
            throw new IllegalArgumentException("Номер курса уже существует: " + course.getId());
        }
    }

    private Project requireProject(String projectCode) {
        Project project = projects.get(projectCode);
        if (project == null) {
            throw new IllegalArgumentException("Неизвестный код проекта: " + projectCode);
        }
        return project;
    }

    private Institute requireInstitute(String instituteCode) {
        for (Faculty faculty : faculties) {
            for (Institute institute : faculty.getInstitutes()) {
                if (institute.getCode().equals(instituteCode)) {
                    return institute;
                }
            }
        }
        throw new IllegalArgumentException("Неизвестный код кафедры: " + instituteCode);
    }
}
