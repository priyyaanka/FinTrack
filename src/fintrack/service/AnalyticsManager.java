package fintrack.service;

import fintrack.model.Transaction;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/** Expense Analytics module. Uses HashMap for category-wise calculations. */
public class AnalyticsManager {
    private final FinanceManager fm;

    public AnalyticsManager(FinanceManager fm) {
        this.fm = fm;
    }

    // ---- Overloaded: all-time and date-range category totals ----
    public HashMap<String, Double> categoryWiseExpenses() {
        return categoryWiseExpenses(LocalDate.MIN, LocalDate.MAX);
    }

    public HashMap<String, Double> categoryWiseExpenses(LocalDate from, LocalDate to) {
        HashMap<String, Double> map = new HashMap<>();
        for (Transaction t : fm.getByType(Transaction.TYPE_EXPENSE)) {
            if (t.getDate().isBefore(from) || t.getDate().isAfter(to)) continue;
            map.merge(t.getCategoryName(), t.getAmount(), Double::sum);
        }
        return map;
    }

    public Map.Entry<String, Double> highestSpendingCategory() {
        Map.Entry<String, Double> best = null;
        for (Map.Entry<String, Double> e : categoryWiseExpenses().entrySet()) {
            if (best == null || e.getValue() > best.getValue()) best = e;
        }
        return best;
    }

    public TreeMap<YearMonth, Double> monthlyExpenses() {
        TreeMap<YearMonth, Double> map = new TreeMap<>();
        for (Transaction t : fm.getByType(Transaction.TYPE_EXPENSE)) {
            map.merge(YearMonth.from(t.getDate()), t.getAmount(), Double::sum);
        }
        return map;
    }

    // ---------- display methods used by the menu ----------
    public void showCategoryWise() {
        HashMap<String, Double> map = categoryWiseExpenses();
        System.out.println("\n--- CATEGORY-WISE EXPENSES ---");
        if (map.isEmpty()) { System.out.println("No expenses recorded yet."); return; }
        for (Map.Entry<String, Double> e : new TreeMap<>(map).entrySet()) {
            System.out.printf("  %-15s Rs. %,12.2f%n", e.getKey(), e.getValue());
        }
        System.out.printf("  %-15s Rs. %,12.2f%n", "TOTAL", fm.getTotal(Transaction.TYPE_EXPENSE));
    }

    public void showHighest() {
        System.out.println("\n--- HIGHEST SPENDING CATEGORY ---");
        Map.Entry<String, Double> best = highestSpendingCategory();
        if (best == null) { System.out.println("No expenses recorded yet."); return; }
        System.out.printf("  %s  (Rs. %,.2f)%n", best.getKey(), best.getValue());
    }

    public void showMonthly() {
        System.out.println("\n--- MONTHLY EXPENSES ---");
        TreeMap<YearMonth, Double> map = monthlyExpenses();
        if (map.isEmpty()) { System.out.println("No expenses recorded yet."); return; }
        for (Map.Entry<YearMonth, Double> e : map.entrySet()) {
            System.out.printf("  %s   Rs. %,12.2f%n", e.getKey(), e.getValue());
        }
    }

    public void showComparison() {
        double income = fm.getTotal(Transaction.TYPE_INCOME);
        double expense = fm.getTotal(Transaction.TYPE_EXPENSE);
        System.out.println("\n--- INCOME vs EXPENSES ---");
        System.out.printf("  Total Income   : Rs. %,.2f%n", income);
        System.out.printf("  Total Expenses : Rs. %,.2f%n", expense);
        System.out.printf("  Difference     : Rs. %,.2f%n", income - expense);
        if (income > 0) {
            System.out.printf("  You spent %.2f%% of your income.%n", expense / income * 100);
        }
        System.out.println(income >= expense ? "  Status: SURPLUS - you are saving money."
                                             : "  Status: DEFICIT - you are spending more than you earn!");
    }

    public void showPercentages() {
        System.out.println("\n--- SPENDING PERCENTAGES ---");
        double total = fm.getTotal(Transaction.TYPE_EXPENSE);
        if (total <= 0) { System.out.println("No expenses recorded yet."); return; }
        for (Map.Entry<String, Double> e : new TreeMap<>(categoryWiseExpenses()).entrySet()) {
            System.out.printf("  %-15s %6.2f%%%n", e.getKey(), e.getValue() / total * 100);
        }
    }
}
