package university;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class ConsoleApp {
    private final University university;
    private final PrintStream out;

    ConsoleApp(University university, PrintStream out) {
        this.university = university;
        this.out = out;
    }

    public static void main(String[] args) {
        PrintStream output = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        ConsoleApp app = new ConsoleApp(University.sample(), output);
        output.println("Университетская информационная система | Java " + Runtime.version());
        if (args.length == 1 && args[0].equals("--demo")) {
            app.demo();
        } else {
            try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
                app.interactive(input);
            }
        }
    }

    private void interactive(Scanner input) {
        out.println("Кафедры: CS, MATH | Проекты: P-01, P-02 | Курсы: 101, 102");
        out.println("Преподаватели: 1001, 1002");
        while (true) {
            out.println("""
                    1 — зарегистрировать научного сотрудника
                    2 — прикрепить к дополнительной кафедре
                    3 — учесть участие в проекте
                    4 — закрепить курс за преподавателем
                    5 — посмотреть сведения и нагрузку
                    0 — выход""");
            try {
                switch (read(input, "Действие")) {
                    case "0" -> { return; }
                    case "1" -> registerResearchAssociate(number(input, "Социальный код"), read(input, "Имя"),
                            read(input, "Электронная почта"), read(input, "Область исследований"), read(input, "Первая кафедра"));
                    case "2" -> attachInstitute(number(input, "Социальный код"), read(input, "Дополнительная кафедра"));
                    case "3" -> recordParticipation(number(input, "Социальный код"), read(input, "Код проекта"),
                            number(input, "Часы"));
                    case "4" -> assignCourse(number(input, "Социальный код преподавателя"), number(input, "Номер курса"));
                    case "5" -> showCard(number(input, "Социальный код"));
                    default -> out.println("Выберите пункт от 0 до 5.");
                }
            } catch (IllegalArgumentException ex) {
                out.println("Отказ. " + ex.getMessage());
            } catch (NoSuchElementException ex) {
                out.println("Ввод завершён.");
                return;
            }
        }
    }

    private String read(Scanner input, String prompt) {
        out.print(prompt + ": ");
        return input.nextLine().strip();
    }

    private int number(Scanner input, String prompt) {
        try {
            return Integer.parseInt(read(input, prompt));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(prompt + " — введите целое число.");
        }
    }

    void registerResearchAssociate(int ssNo, String name, String email, String field, String institute) {
        university.registerResearchAssociate(ssNo, name, email, field, institute);
        out.printf("Зарегистрирован сотрудник %d. Всего сотрудников: %d%n", ssNo, university.employeeCount());
    }

    void attachInstitute(int ssNo, String institute) {
        university.attachInstitute(ssNo, institute);
        out.printf("Сотрудник %d прикреплён к кафедре %s.%n", ssNo, institute);
    }

    public void recordParticipation(int ssNo, String projectCode, int hours) {
        university.recordParticipation(ssNo, projectCode, hours);
        out.printf("Учтено участие: сотрудник %d, проект %s, %d ч.%n", ssNo, projectCode, hours);
    }

    void assignCourse(int ssNo, int courseId) {
        university.assignCourse(ssNo, courseId);
        out.printf("Курс %d закреплён за преподавателем %d.%n", courseId, ssNo);
    }

    public void showCard(int ssNo) {
        ResearchAssociate employee = university.findResearchAssociate(ssNo);
        out.printf("%nКарточка %d | %s | %s%n", ssNo, employee.getName(), employee.getEmail());
        out.println("Область исследований: " + employee.getFieldOfStudy());
        for (Institute institute : employee.getInstitutes()) {
            out.printf("Кафедра %s — %s (%s)%n", institute.getCode(), institute.getName(), institute.getAddress());
        }
        for (Participation participation : employee.getParticipations()) {
            Project project = participation.getProject();
            out.printf("Проект %s — %s (%s — %s): %d ч.%n",
                    project.getCode(), project.getName(), project.getStart(), project.getEnd(), participation.getHours());
        }
        long projectHours = employee.getParticipations().stream().mapToLong(Participation::getHours).sum();
        out.println("Всего по проектам: " + projectHours + " ч.");
        if (employee instanceof Lecturer lecturer) {
            for (Course course : lecturer.getCourses()) {
                out.printf(Locale.ROOT, "Курс %d — %s: %.1f ч./нед.%n",
                        course.getId(), course.getName(), course.getWeeklyHours());
            }
            double weeklyHours = lecturer.getCourses().stream().mapToDouble(Course::getWeeklyHours).sum();
            out.printf(Locale.ROOT, "Учебная нагрузка: %.1f ч./нед.%n", weeklyHours);
        }
    }

    private void demo() {
        registerResearchAssociate(2001, "Ирина Орлова", "orlova@example.test", "UML", "CS");
        attachInstitute(2001, "MATH");
        recordParticipation(2001, "P-01", 18);
        showCard(2001);
        assignCourse(1001, 102);
        showCard(1001);
        out.println("Демонстрация завершена.");
    }
}
