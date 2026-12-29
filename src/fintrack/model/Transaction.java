package fintrack.model;

import fintrack.exception.InvalidInputException;
import java.time.LocalDate;

/**
 * Abstract parent of Income and Expense.
 * Demonstrates: abstraction, encapsulation, constructor overloading.
 */
public abstract class Transaction implements Storable {
    public static final String TYPE_INCOME = "INCOME";
    public static final String TYPE_EXPENSE = "EXPENSE";

    private final int id;
    private double amount;
    private LocalDate date;
    private String description;

    // Constructor 1: date defaults to today
    public Transaction(int id, double amount, String description) throws InvalidInputException {
        this(id, amount, LocalDate.now(), description);
    }

    // Constructor 2: explicit date
    public Transaction(int id, double amount, LocalDate date, String description)
            throws InvalidInputException {
        this.id = id;
        setAmount(amount);
        setDate(date);
        setDescription(description);
    }

    // Each subclass decides its own type and category name (runtime polymorphism)
    public abstract String getType();

    public abstract String getCategoryName();

    public int getId() { return id; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }

    public void setAmount(double amount) throws InvalidInputException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidInputException("Amount must be greater than 0.");
        }
        this.amount = amount;
    }

    public void setDate(LocalDate date) throws InvalidInputException {
        if (date == null) {
            throw new InvalidInputException("Date cannot be empty.");
        }
        this.date = date;
    }

    public void setDescription(String description) {
        // '|' is our file separator, so it is replaced to keep the file safe
        this.description = (description == null) ? "" : description.trim().replace("|", "/");
    }

    public static String header() {
        return String.format("%-5s %-8s %-15s %12s  %-10s  %s",
                "ID", "TYPE", "CATEGORY", "AMOUNT", "DATE", "DESCRIPTION");
    }

    @Override
    public String toString() {
        return String.format("%-5d %-8s %-15s %12.2f  %-10s  %s",
                id, getType(), getCategoryName(), amount, date, description);
    }
}
