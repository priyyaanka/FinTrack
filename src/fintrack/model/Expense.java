package fintrack.model;

import fintrack.exception.InvalidInputException;
import java.time.LocalDate;

public class Expense extends Transaction {
    private ExpenseCategory category;

    public Expense(int id, double amount, String description, ExpenseCategory category)
            throws InvalidInputException {
        super(id, amount, description);
        setCategory(category);
    }

    public Expense(int id, double amount, LocalDate date, String description, ExpenseCategory category)
            throws InvalidInputException {
        super(id, amount, date, description);
        setCategory(category);
    }

    public ExpenseCategory getCategory() { return category; }

    public void setCategory(ExpenseCategory category) throws InvalidInputException {
        if (category == null) throw new InvalidInputException("Category cannot be empty.");
        this.category = category;
    }

    @Override
    public String getType() { return TYPE_EXPENSE; }

    @Override
    public String getCategoryName() { return category.getDisplayName(); }

    @Override
    public String toFileString() {
        return TYPE_EXPENSE + "|" + getId() + "|" + getAmount() + "|" + getDate() + "|"
                + category.name() + "|" + getDescription();
    }
}
