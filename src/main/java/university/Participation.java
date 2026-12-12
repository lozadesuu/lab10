package university;

public final class Participation {
    private final ResearchAssociate employee;
    private final Project project;
    private final int hours;

    Participation(ResearchAssociate employee, Project project, int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Часы участия должны быть положительным целым числом.");
        }
        this.employee = employee;
        this.project = project;
        this.hours = hours;
    }

    public ResearchAssociate getEmployee() { return employee; }
    public Project getProject() { return project; }
    public int getHours() { return hours; }
}
