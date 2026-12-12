package university;

public abstract class Employee {
    private final int ssNo;
    private final String name;
    private final String email;

    protected Employee(int ssNo, String name, String email) {
        if (ssNo <= 0 || name.isBlank() || email.isBlank()) {
            throw new IllegalArgumentException("Укажите положительный код, имя и электронную почту.");
        }
        this.ssNo = ssNo;
        this.name = name;
        this.email = email;
    }

    public int getSsNo() { return ssNo; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
