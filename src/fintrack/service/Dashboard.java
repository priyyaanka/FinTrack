package fintrack.service;

import fintrack.model.Budget;
import fintrack.model.Transaction;
import java.time.LocalDate;
import java.time.YearMonth;

/** Dashboard module: recalculates everything from the transaction list every time it is shown. */
public class Dashboard {
    private final FinanceManager fm;

    public Dashboard(FinanceManager fm) {
        this.fm = fm;
    }

    public void display() {
        double income = fm.getTotal(Transaction.TYPE_INCOME);
        double expense = fm.getTotal(Transaction.TYPE_EXPENSE);
        double balance = income - expense;
        double savings = income - expense;

        YearMonth now = YearMonth.now();
        LocalDate start = now.atDay(1);
        LocalDate end = now.atEndOfMonth();
        double mIncome = fm.getTotal(Transaction.TYPE_INCOME, start, end);
        double mExpense = fm.getTotal(Transaction.TYPE_EXPENSE, start, end);

        System.out.println("\n==================== DASHBOARD ====================");
        System.out.println("  User: " + fm.getUser().getName());
        System.out.println("---------------------------------------------------");
        System.out.printf("  Total Income     : Rs. %,12.2f%n", income);
        System.out.printf("  Total Expenses   : Rs. %,12.2f%n", expense);
        System.out.printf("  Current Balance  : Rs. %,12.2f%n", balance);
        System.out.printf("  Total Savings    : Rs. %,12.2f%n", savings);
        System.out.println("---------------------------------------------------");
        System.out.println("  Monthly Summary (" + now + ")");
        System.out.printf("    Income this month   : Rs. %,12.2f%n", mIncome);
        System.out.printf("    Expenses this month : Rs. %,12.2f%n", mExpense);
        System.out.printf("    Saved this month    : Rs. %,12.2f%n", mIncome - mExpense);
        Budget b = fm.getBudget();
        if (b.getMonthlyBudget() > 0) {
            System.out.printf("    Monthly budget      : Rs. %,12.2f  (%.1f%% used, %s)%n",
                    b.getMonthlyBudget(), b.getUtilization(mExpense), b.checkAlert(mExpense));
        } else {
            System.out.println("    Monthly budget      : not set");
        }
        System.out.println("  Total transactions: " + fm.getTransactionCount());
        System.out.println("===================================================");
    }
}
