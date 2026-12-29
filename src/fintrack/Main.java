package fintrack;

import fintrack.exception.InvalidInputException;
import fintrack.exception.TransactionNotFoundException;
import fintrack.model.*;
import fintrack.service.*;
import fintrack.util.InputHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;

/** Only menus live here. All logic is inside the other classes. */
public class Main {
    private final FinanceManager fm = new FinanceManager();
    private final FileManager fileManager = new FileManager();
    private final Dashboard dashboard = new Dashboard(fm);
    private final AnalyticsManager analytics = new AnalyticsManager(fm);
    private final ReportGenerator reports = new ReportGenerator(fm);
    private final TransactionHistory history = new TransactionHistory(fm);

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("=============================================");
        System.out.println("   FINTRACK - PERSONAL FINANCE & EXPENSE MANAGER");
        System.out.println("=============================================");

        boolean firstRun = !fileManager.dataExists();
        fileManager.load(fm);
        if (firstRun) {
            fm.getUser().setName(InputHelper.readString("Welcome! Enter your name: ", "Student"));
            save();
        } else {
            System.out.println("Data loaded: " + fm.getTransactionCount() + " transaction(s). Welcome back, "
                    + fm.getUser().getName() + "!");
        }

        boolean running = true;
        while (running) {
            System.out.println("\n=========== MAIN MENU ===========");
            System.out.println("  1. Dashboard");
            System.out.println("  2. Income Management");
            System.out.println("  3. Expense Management");
            System.out.println("  4. Expense Analytics");
            System.out.println("  5. Budget Management");
            System.out.println("  6. Reports");
            System.out.println("  7. Transaction History");
            System.out.println("  0. Exit");
            switch (InputHelper.readInt("Choose: ")) {
                case 1: dashboard.display(); break;
                case 2: incomeMenu(); break;
                case 3: expenseMenu(); break;
                case 4: analyticsMenu(); break;
                case 5: budgetMenu(); break;
                case 6: reportsMenu(); break;
                case 7: historyMenu(); break;
                case 0: running = false; break;
                default: System.out.println("Invalid choice. Try again.");
            }
        }
        save();
        System.out.println("Data saved. Goodbye!");
    }

    private void save() {
        try {
            fileManager.save(fm);
        } catch (IOException e) {
            System.out.println("ERROR: could not save data: " + e.getMessage());
        }
    }

    // ================= INCOME =================
    private void incomeMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- INCOME MANAGEMENT ---");
            System.out.println("  1. Add income\n  2. Update income\n  3. Delete income\n  4. Display all income\n  0. Back");
            switch (InputHelper.readInt("Choose: ")) {
                case 1: addIncome(); break;
                case 2: updateIncome(); break;
                case 3: deleteRecord(Transaction.TYPE_INCOME); break;
                case 4: showByType(Transaction.TYPE_INCOME); break;
                case 0: back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addIncome() {
        System.out.println("\n--- ADD INCOME ---");
        try {
            IncomeCategory.printMenu();
            IncomeCategory cat = IncomeCategory.fromChoice(InputHelper.readInt("Category: "));
            double amount = InputHelper.readPositiveDouble("Amount (Rs.): ");
            LocalDate date = InputHelper.readDate("Date yyyy-MM-dd (Enter = today): ", LocalDate.now());
            String desc = InputHelper.readString("Description (optional): ", "");
            Income inc = new Income(fm.generateId(), amount, date, desc, cat);
            fm.addTransaction(inc);
            save();
            System.out.println("Income added. ID = " + inc.getId());
        } catch (InvalidInputException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateIncome() {
        System.out.println("\n--- UPDATE INCOME ---");
        try {
            int id = InputHelper.readInt("Income ID to update: ");
            Transaction old = fm.findById(id);
            if (!(old instanceof Income)) {
                System.out.println("ID " + id + " is not an income record.");
                return;
            }
            Income oldInc = (Income) old;
            System.out.println("Current: " + oldInc);
            System.out.println("(Press Enter to keep the current value)");
            IncomeCategory.printMenu();
            IncomeCategory cat = IncomeCategory.fromChoice(
                    InputHelper.readInt("Category: ", oldInc.getCategory().ordinal() + 1));
            double amount = InputHelper.readPositiveDouble("Amount: ", oldInc.getAmount());
            LocalDate date = InputHelper.readDate("Date: ", oldInc.getDate());
            String desc = InputHelper.readString("Description: ", oldInc.getDescription());
            fm.updateTransaction(new Income(id, amount, date, desc, cat));
            save();
            System.out.println("Income updated.");
        } catch (InvalidInputException | TransactionNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= EXPENSE =================
    private void expenseMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- EXPENSE MANAGEMENT ---");
            System.out.println("  1. Add expense\n  2. Update expense\n  3. Delete expense\n  4. Display all expenses\n  0. Back");
            switch (InputHelper.readInt("Choose: ")) {
                case 1: addExpense(); break;
                case 2: updateExpense(); break;
                case 3: deleteRecord(Transaction.TYPE_EXPENSE); break;
                case 4: showByType(Transaction.TYPE_EXPENSE); break;
                case 0: back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addExpense() {
        System.out.println("\n--- ADD EXPENSE ---");
        try {
            ExpenseCategory.printMenu();
            ExpenseCategory cat = ExpenseCategory.fromChoice(InputHelper.readInt("Category: "));
            double amount = InputHelper.readPositiveDouble("Amount (Rs.): ");
            LocalDate date = InputHelper.readDate("Date yyyy-MM-dd (Enter = today): ", LocalDate.now());
            String desc = InputHelper.readString("Description (optional): ", "");
            Expense exp = new Expense(fm.generateId(), amount, date, desc, cat);
            fm.addTransaction(exp);
            save();
            System.out.println("Expense added. ID = " + exp.getId());
            showBudgetAlerts();
        } catch (InvalidInputException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateExpense() {
        System.out.println("\n--- UPDATE EXPENSE ---");
        try {
            int id = InputHelper.readInt("Expense ID to update: ");
            Transaction old = fm.findById(id);
            if (!(old instanceof Expense)) {
                System.out.println("ID " + id + " is not an expense record.");
                return;
            }
            Expense oldExp = (Expense) old;
            System.out.println("Current: " + oldExp);
            System.out.println("(Press Enter to keep the current value)");
            ExpenseCategory.printMenu();
            ExpenseCategory cat = ExpenseCategory.fromChoice(
                    InputHelper.readInt("Category: ", oldExp.getCategory().ordinal() + 1));
            double amount = InputHelper.readPositiveDouble("Amount: ", oldExp.getAmount());
            LocalDate date = InputHelper.readDate("Date: ", oldExp.getDate());
            String desc = InputHelper.readString("Description: ", oldExp.getDescription());
            fm.updateTransaction(new Expense(id, amount, date, desc, cat));
            save();
            System.out.println("Expense updated.");
            showBudgetAlerts();
        } catch (InvalidInputException | TransactionNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ============ shared by income and expense ============
    private void deleteRecord(String type) {
        try {
            int id = InputHelper.readInt("ID to delete: ");
            Transaction t = fm.findById(id);
            if (!t.getType().equals(type)) {
                System.out.println("ID " + id + " is not an " + type.toLowerCase() + " record.");
                return;
            }
            System.out.println(t);
            if (InputHelper.confirm("Delete this record?")) {
                fm.deleteTransaction(id);
                save();
                System.out.println("Deleted.");
            } else {
                System.out.println("Cancelled.");
            }
        } catch (TransactionNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void showByType(String type) {
        java.util.List<Transaction> list = fm.getByType(type);
        System.out.println("\n--- ALL " + type + " RECORDS ---");
        if (list.isEmpty()) { System.out.println("No records yet."); return; }
        System.out.println(Transaction.header());
        double total = 0;
        for (Transaction t : list) {
            System.out.println(t);
            total += t.getAmount();
        }
        System.out.printf("Total: Rs. %,.2f  (%d record(s))%n", total, list.size());
    }

    // ================= ANALYTICS =================
    private void analyticsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- EXPENSE ANALYTICS ---");
            System.out.println("  1. Category-wise expenses\n  2. Highest spending category\n  3. Monthly expenses");
            System.out.println("  4. Income vs expenses\n  5. Spending percentages\n  0. Back");
            switch (InputHelper.readInt("Choose: ")) {
                case 1: analytics.showCategoryWise(); break;
                case 2: analytics.showHighest(); break;
                case 3: analytics.showMonthly(); break;
                case 4: analytics.showComparison(); break;
                case 5: analytics.showPercentages(); break;
                case 0: back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // ================= BUDGET =================
    private void budgetMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- BUDGET MANAGEMENT ---");
            System.out.println("  1. Set monthly budget\n  2. Set category budget\n  3. View budget status\n  0. Back");
            switch (InputHelper.readInt("Choose: ")) {
                case 1:
                    try {
                        fm.getBudget().setMonthlyBudget(InputHelper.readPositiveDouble("Monthly budget (Rs.): "));
                        save();
                        System.out.println("Monthly budget saved.");
                        showBudgetAlerts();
                    } catch (InvalidInputException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 2:
                    try {
                        ExpenseCategory.printMenu();
                        ExpenseCategory cat = ExpenseCategory.fromChoice(InputHelper.readInt("Category: "));
                        fm.getBudget().setCategoryBudget(cat, InputHelper.readPositiveDouble("Budget for " + cat.getDisplayName() + " (Rs.): "));
                        save();
                        System.out.println("Category budget saved.");
                        showBudgetAlerts();
                    } catch (InvalidInputException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 3: showBudgetStatus(); break;
                case 0: back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private LocalDate monthStart() { return YearMonth.now().atDay(1); }
    private LocalDate monthEnd() { return YearMonth.now().atEndOfMonth(); }

    private void showBudgetStatus() {
        Budget b = fm.getBudget();
        double spent = fm.getTotal(Transaction.TYPE_EXPENSE, monthStart(), monthEnd());
        System.out.println("\n--- BUDGET STATUS (" + YearMonth.now() + ") ---");
        if (b.getMonthlyBudget() <= 0) {
            System.out.println("Monthly budget: NOT SET");
        } else {
            System.out.printf("  Monthly budget : Rs. %,.2f%n", b.getMonthlyBudget());
            System.out.printf("  Spent          : Rs. %,.2f%n", spent);
            System.out.printf("  Remaining      : Rs. %,.2f%n", b.getRemaining(spent));
            System.out.printf("  Utilization    : %.2f%%%n", b.getUtilization(spent));
            System.out.println("  Status         : " + b.checkAlert(spent));
        }
        java.util.HashMap<String, Double> perCat = analytics.categoryWiseExpenses(monthStart(), monthEnd());
        boolean any = false;
        for (ExpenseCategory c : ExpenseCategory.values()) {
            if (b.getCategoryBudget(c) <= 0) continue;
            if (!any) { System.out.println("\n  Category budgets:"); any = true; }
            double cs = perCat.getOrDefault(c.getDisplayName(), 0.0);
            System.out.printf("    %-14s budget %,10.2f | spent %,10.2f | left %,10.2f | %6.2f%% | %s%n",
                    c.getDisplayName(), b.getCategoryBudget(c), cs, b.getRemaining(c, cs),
                    b.getUtilization(c, cs), b.checkAlert(c, cs));
        }
    }

    /** Prints a warning if 75% is consumed or the budget is exceeded. */
    private void showBudgetAlerts() {
        Budget b = fm.getBudget();
        double spent = fm.getTotal(Transaction.TYPE_EXPENSE, monthStart(), monthEnd());
        printAlert("Monthly budget", b.checkAlert(spent), b.getUtilization(spent));
        java.util.HashMap<String, Double> perCat = analytics.categoryWiseExpenses(monthStart(), monthEnd());
        for (ExpenseCategory c : ExpenseCategory.values()) {
            double cs = perCat.getOrDefault(c.getDisplayName(), 0.0);
            printAlert(c.getDisplayName() + " budget", b.checkAlert(c, cs), b.getUtilization(c, cs));
        }
    }

    private void printAlert(String name, String status, double percent) {
        if (status.startsWith("EXCEEDED")) {
            System.out.printf("  !!! ALERT: %s EXCEEDED (%.1f%% used)%n", name, percent);
        } else if (status.startsWith("WARNING")) {
            System.out.printf("  ! WARNING: %s - %.1f%% already used%n", name, percent);
        }
    }

    // ================= REPORTS =================
    private void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- REPORTS ---");
            System.out.println("  1. Weekly report (last 7 days)\n  2. Monthly report\n  3. Custom date-range report\n  0. Back");
            try {
                switch (InputHelper.readInt("Choose: ")) {
                    case 1: reports.generate(); break;
                    case 2:
                        int month = InputHelper.readInt("Month (1-12): ");
                        int year = InputHelper.readInt("Year (e.g. 2026): ");
                        reports.generate(month, year);
                        break;
                    case 3:
                        LocalDate from = InputHelper.readDate("From (yyyy-MM-dd): ");
                        LocalDate to = InputHelper.readDate("To   (yyyy-MM-dd): ");
                        reports.generate(from, to);
                        break;
                    case 0: back = true; break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ================= HISTORY =================
    private void historyMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- TRANSACTION HISTORY ---");
            System.out.println("  1. Display all\n  2. Search by transaction ID\n  3. Filter by category");
            System.out.println("  4. Filter by date\n  5. Sort by amount\n  6. Sort by date\n  0. Back");
            switch (InputHelper.readInt("Choose: ")) {
                case 1: history.showAll(); break;
                case 2: history.searchById(InputHelper.readInt("Transaction ID: ")); break;
                case 3:
                    System.out.println("Categories: Pocket Money, Salary, Freelancing, Gifts, Food, Travel, Shopping,");
                    System.out.println("            Education, Bills, Entertainment, Healthcare, Others");
                    history.filterByCategory(InputHelper.readString("Category name: "));
                    break;
                case 4: history.filterByDate(InputHelper.readDate("Date (yyyy-MM-dd): ")); break;
                case 5: history.sortByAmount(askAscending("Order: 1. Low to high  2. High to low : ")); break;
                case 6: history.sortByDate(askAscending("Order: 1. Oldest first  2. Newest first : ")); break;
                case 0: back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private boolean askAscending(String prompt) {
        return InputHelper.readInt(prompt, 1) != 2;
    }
}
