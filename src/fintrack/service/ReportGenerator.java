package fintrack.service;

import fintrack.exception.InvalidInputException;
import fintrack.model.Transaction;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Reports module. generate(...) is overloaded: weekly, monthly, custom range. */
public class ReportGenerator {
    private final FinanceManager fm;

    public ReportGenerator(FinanceManager fm) {
        this.fm = fm;
    }

    /** Weekly report = last 7 days including today. */
    public void generate() throws InvalidInputException {
        LocalDate today = LocalDate.now();
        generate(today.minusDays(6), today);
    }

    /** Monthly report for the given month and year. */
    public void generate(int month, int year) throws InvalidInputException {
        try {
            YearMonth ym = YearMonth.of(year, month);
            generate(ym.atDay(1), ym.atEndOfMonth());
        } catch (DateTimeException e) {
            throw new InvalidInputException("Invalid month/year.");
        }
    }

    /** Custom date-range report (the other two call this one). */
    public void generate(LocalDate from, LocalDate to) throws InvalidInputException {
        if (from.isAfter(to)) {
            throw new InvalidInputException("Start date cannot be after end date.");
        }
        List<Transaction> list = fm.getTransactionsBetween(from, to);
        double income = 0, expense = 0;
        TreeMap<String, Double> incomeByCat = new TreeMap<>();
        TreeMap<String, Double> expenseByCat = new TreeMap<>();

        for (Transaction t : list) {                         // polymorphism: same call, different class
            if (t.getType().equals(Transaction.TYPE_INCOME)) {
                income += t.getAmount();
                incomeByCat.merge(t.getCategoryName(), t.getAmount(), Double::sum);
            } else {
                expense += t.getAmount();
                expenseByCat.merge(t.getCategoryName(), t.getAmount(), Double::sum);
            }
        }

        System.out.println("\n================== REPORT ==================");
        System.out.println("  Period: " + from + " to " + to);
        System.out.println("--------------------------------------------");
        System.out.printf("  Income   : Rs. %,12.2f%n", income);
        System.out.printf("  Expenses : Rs. %,12.2f%n", expense);
        System.out.printf("  Savings  : Rs. %,12.2f%n", income - expense);
        printBreakdown("Income by category", incomeByCat, income);
        printBreakdown("Expenses by category", expenseByCat, expense);

        System.out.println("\n  Transactions in this period: " + list.size());
        if (!list.isEmpty()) {
            System.out.println("  " + Transaction.header());
            for (Transaction t : list) System.out.println("  " + t);
        }
        System.out.println("============================================");
    }

    private void printBreakdown(String title, Map<String, Double> map, double total) {
        System.out.println("\n  " + title + ":");
        if (map.isEmpty()) { System.out.println("    (none)"); return; }
        for (Map.Entry<String, Double> e : map.entrySet()) {
            System.out.printf("    %-15s Rs. %,12.2f  (%5.1f%%)%n",
                    e.getKey(), e.getValue(), e.getValue() / total * 100);
        }
    }
}
