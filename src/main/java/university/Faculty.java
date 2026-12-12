package university;

import java.util.List;

public final class Faculty {
    private final String name;
    private final Employee dean;
    private final List<Institute> institutes;

    Faculty(String name, Employee dean, List<Institute> institutes) {
        this.name = name;
        this.dean = dean;
        this.institutes = List.copyOf(institutes);
        if (this.institutes.isEmpty()) {
            throw new IllegalArgumentException("У факультета должна быть хотя бы одна кафедра.");
        }
    }

    public String getName() { return name; }
    public Employee getDean() { return dean; }
    public List<Institute> getInstitutes() { return institutes; }
}
