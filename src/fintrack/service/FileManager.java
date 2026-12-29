package fintrack.service;

import fintrack.exception.InvalidInputException;
import fintrack.model.*;
import java.io.*;
import java.time.LocalDate;
import java.util.Map;

/**
 * File handling: saves and loads everything as readable text files.
 * Format of transactions.txt:  TYPE|ID|AMOUNT|DATE|CATEGORY|DESCRIPTION
 */
public class FileManager {
    private final String transactionFile;
    private final String budgetFile;

    public FileManager() {
        this("data/transactions.txt", "data/budget.txt");
    }

    public FileManager(String transactionFile, String budgetFile) {
        this.transactionFile = transactionFile;
        this.budgetFile = budgetFile;
    }

    public boolean dataExists() {
        return new File(budgetFile).exists() || new File(transactionFile).exists();
    }

    public void save(FinanceManager fm) throws IOException {
        File folder = new File(transactionFile).getParentFile();
        if (folder != null) folder.mkdirs();

        try (BufferedWriter w = new BufferedWriter(new FileWriter(transactionFile))) {
            for (Transaction t : fm.getAllTransactions()) {
                w.write(t.toFileString());
                w.newLine();
            }
        }
        try (BufferedWriter w = new BufferedWriter(new FileWriter(budgetFile))) {
            w.write("USER|" + fm.getUser().getName());
            w.newLine();
            w.write("MONTHLY|" + fm.getBudget().getMonthlyBudget());
            w.newLine();
            for (Map.Entry<ExpenseCategory, Double> e : fm.getBudget().getCategoryBudgets().entrySet()) {
                w.write("CATEGORY|" + e.getKey().name() + "|" + e.getValue());
                w.newLine();
            }
        }
    }

    /** Loads saved data into the manager. Bad lines are skipped with a warning. */
    public void load(FinanceManager fm) {
        loadTransactions(fm);
        loadBudget(fm);
    }

    private void loadTransactions(FinanceManager fm) {
        File f = new File(transactionFile);
        if (!f.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            int lineNo = 0;
            while ((line = r.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                try {
                    fm.addTransaction(parseTransaction(line));
                } catch (Exception e) {
                    System.out.println("Warning: skipped bad line " + lineNo + " in " + transactionFile);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + transactionFile + ": " + e.getMessage());
        }
    }

    private Transaction parseTransaction(String line) throws InvalidInputException {
        String[] p = line.split("\\|", 6);
        int id = Integer.parseInt(p[0 + 1]);
        double amount = Double.parseDouble(p[2]);
        LocalDate date = LocalDate.parse(p[3]);
        String desc = p.length > 5 ? p[5] : "";
        if (p[0].equals(Transaction.TYPE_INCOME)) {
            return new Income(id, amount, date, desc, IncomeCategory.valueOf(p[4]));
        } else if (p[0].equals(Transaction.TYPE_EXPENSE)) {
            return new Expense(id, amount, date, desc, ExpenseCategory.valueOf(p[4]));
        }
        throw new InvalidInputException("Unknown transaction type");
    }

    private void loadBudget(FinanceManager fm) {
        File f = new File(budgetFile);
        if (!f.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] p = line.split("\\|");
                try {
                    if (p[0].equals("USER") && p.length > 1) {
                        fm.getUser().setName(p[1]);
                    } else if (p[0].equals("MONTHLY")) {
                        double amt = Double.parseDouble(p[1]);
                        if (amt > 0) fm.getBudget().setMonthlyBudget(amt);
                    } else if (p[0].equals("CATEGORY")) {
                        fm.getBudget().setCategoryBudget(ExpenseCategory.valueOf(p[1]), Double.parseDouble(p[2]));
                    }
                } catch (Exception e) {
                    System.out.println("Warning: skipped bad line in " + budgetFile);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + budgetFile + ": " + e.getMessage());
        }
    }
}
