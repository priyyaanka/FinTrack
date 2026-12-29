package fintrack.model;

import fintrack.exception.InvalidInputException;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores only the LIMITS. Spending is always taken live from the transactions,
 * so budget results are never out of date.
 * Demonstrates: encapsulation, method overloading, HashMap.
 */
public class Budget {
    public static final double WARNING_PERCENT = 75.0;

    private double monthlyBudget;
    private final HashMap<ExpenseCategory, Double> categoryBudgets = new HashMap<>();

    public Budget() {
        this(0);
    }

    public Budget(double monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }

    public double getMonthlyBudget() { return monthlyBudget; }

    public void setMonthlyBudget(double amount) throws InvalidInputException {
        if (amount <= 0) throw new InvalidInputException("Budget must be greater than 0.");
        this.monthlyBudget = amount;
    }

    public void setCategoryBudget(ExpenseCategory category, double amount) throws InvalidInputException {
        if (amount <= 0) throw new InvalidInputException("Budget must be greater than 0.");
        categoryBudgets.put(category, amount);
    }

    public double getCategoryBudget(ExpenseCategory category) {
        return categoryBudgets.getOrDefault(category, 0.0);
    }

    public Map<ExpenseCategory, Double> getCategoryBudgets() {
        return new HashMap<>(categoryBudgets);
    }

    // ---- Overloaded: overall budget vs category budget ----
    public double getRemaining(double spent) {
        return monthlyBudget - spent;
    }

    public double getRemaining(ExpenseCategory category, double spent) {
        return getCategoryBudget(category) - spent;
    }

    public double getUtilization(double spent) {
        return percent(monthlyBudget, spent);
    }

    public double getUtilization(ExpenseCategory category, double spent) {
        return percent(getCategoryBudget(category), spent);
    }

    public String checkAlert(double spent) {
        return statusFor(monthlyBudget, spent);
    }

    public String checkAlert(ExpenseCategory category, double spent) {
        return statusFor(getCategoryBudget(category), spent);
    }

    private double percent(double limit, double spent) {
        return limit > 0 ? (spent / limit) * 100.0 : 0.0;
    }

    private String statusFor(double limit, double spent) {
        if (limit <= 0) return "NOT SET";
        if (spent > limit) return "EXCEEDED";
        if (percent(limit, spent) >= WARNING_PERCENT) return "WARNING (75% or more used)";
        return "OK";
    }
}
