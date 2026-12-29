package fintrack.model;

public class User {
    private String name;
    private final String currency;

    public User() {
        this("Student");
    }

    public User(String name) {
        this.name = name;
        this.currency = "Rs.";
    }

    public String getName() { return name; }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) this.name = name.trim().replace("|", "/");
    }

    public String getCurrency() { return currency; }
}
