package fintrack.model;

import fintrack.exception.InvalidInputException;
import java.time.LocalDate;

public class Income extends Transaction {
    private IncomeCategory category;

    public Income(int id, double amount, String description, IncomeCategory category)
            throws InvalidInputException {
        super(id, amount, description);
        setCategory(category);
    }

    public Income(int id, double amount, LocalDate date, String description, IncomeCategory category)
            throws InvalidInputException {
        super(id, amount, date, description);
        setCategory(category);
    }

    public IncomeCategory getCategory() { return category; }

    public void setCategory(IncomeCategory category) throws InvalidInputException {
        if (category == null) throw new InvalidInputException("Category cannot be empty.");
        this.category = category;
    }

    @Override
    public String getType() { return TYPE_INCOME; }

    @Override
    public String getCategoryName() { return category.getDisplayName(); }

    @Override
    public String toFileString() {
        return TYPE_INCOME + "|" + getId() + "|" + getAmount() + "|" + getDate() + "|"
                + category.name() + "|" + getDescription();
    }
}
