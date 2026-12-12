package university;

public final class Course {
    private final int id;
    private final String name;
    private final float weeklyHours;

    Course(int id, String name, float weeklyHours) {
        if (id <= 0 || name.isBlank() || !Float.isFinite(weeklyHours) || weeklyHours <= 0) {
            throw new IllegalArgumentException("Укажите положительный номер курса, название и часы в неделю.");
        }
        this.id = id;
        this.name = name;
        this.weeklyHours = weeklyHours;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public float getWeeklyHours() { return weeklyHours; }
}
