package university;

import java.time.LocalDate;

public final class Project {
    private final String code;
    private final String name;
    private final LocalDate start;
    private final LocalDate end;

    Project(String code, String name, LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Дата окончания проекта предшествует дате начала.");
        }
        this.code = code;
        this.name = name;
        this.start = start;
        this.end = end;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public LocalDate getStart() { return start; }
    public LocalDate getEnd() { return end; }
}
