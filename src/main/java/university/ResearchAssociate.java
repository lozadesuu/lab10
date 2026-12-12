package university;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class ResearchAssociate extends Employee {
    private final String fieldOfStudy;
    private final Set<Institute> institutes = new LinkedHashSet<>();
    private final Map<Project, Participation> participations = new LinkedHashMap<>();

    ResearchAssociate(int ssNo, String name, String email, String fieldOfStudy, Institute firstInstitute) {
        super(ssNo, name, email);
        if (fieldOfStudy.isBlank()) {
            throw new IllegalArgumentException("Укажите область исследований.");
        }
        this.fieldOfStudy = fieldOfStudy;
        institutes.add(Objects.requireNonNull(firstInstitute));
    }

    void addInstitute(Institute institute) {
        if (!institutes.add(institute)) {
            throw new IllegalArgumentException("Сотрудник уже прикреплён к этой кафедре.");
        }
    }

    void putParticipation(Project project, int hours) {
        Participation participation = new Participation(this, project, hours);
        participations.put(project, participation);
    }

    public String getFieldOfStudy() { return fieldOfStudy; }
    public List<Institute> getInstitutes() { return List.copyOf(institutes); }
    public List<Participation> getParticipations() { return List.copyOf(participations.values()); }
}
