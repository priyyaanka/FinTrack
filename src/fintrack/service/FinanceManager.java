package fintrack.service;

import fintrack.exception.TransactionNotFoundException;
import fintrack.model.Budget;
import fintrack.model.Transaction;
import fintrack.model.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The single source of truth. Every other class READS the same list,
 * so all modules stay consistent after add / update / delete.
 */
public class FinanceManager {
    private final ArrayList<Transaction> transactions = new ArrayList<>();
    private final Budget budget = new Budget();
    private final User user = new User();
    private int nextId = 1;

    public Budget getBudget() { return budget; }
    public User getUser() { return user; }

    public int generateId() {
        return nextId++;
    }

    // ---------- CREATE ----------
    public void addTransaction(Transaction t) {
        transactions.add(t);
        if (t.getId() >= nextId) nextId = t.getId() + 1;   // keeps IDs unique after loading a file
    }

    // ---------- READ ----------
    public Transaction findById(int id) throws TransactionNotFoundException {
        for (Transaction t : transactions) {
            if (t.getId() == id) return t;
        }
        throw new TransactionNotFoundException(id);
    }

    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);       // copy: outside code cannot break our list
    }

    public List<Transaction> getByType(String type) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getType().equals(type)) result.add(t);
        }
        return result;
    }

    public List<Transaction> getTransactionsBetween(LocalDate from, LocalDate to) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (!t.getDate().isBefore(from) && !t.getDate().isAfter(to)) result.add(t);
        }
        result.sort(Comparator.comparing(Transaction::getDate).thenComparing(Transaction::getId));
        return result;
    }

    // ---------- UPDATE (replace record having the same ID) ----------
    public void updateTransaction(Transaction updated) throws TransactionNotFoundException {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == updated.getId()) {
                transactions.set(i, updated);
                return;
            }
        }
        throw new TransactionNotFoundException(updated.getId());
    }

    // ---------- DELETE ----------
    public Transaction deleteTransaction(int id) throws TransactionNotFoundException {
        Transaction t = findById(id);
        transactions.remove(t);
        return t;
    }

    // ---------- TOTALS (overloaded) ----------
    public double getTotal(String type) {
        double sum = 0;
        for (Transaction t : transactions) {
            if (t.getType().equals(type)) sum += t.getAmount();
        }
        return sum;
    }

    public double getTotal(String type, LocalDate from, LocalDate to) {
        double sum = 0;
        for (Transaction t : transactions) {
            if (t.getType().equals(type) && !t.getDate().isBefore(from) && !t.getDate().isAfter(to)) {
                sum += t.getAmount();
            }
        }
        return sum;
    }

    public double getBalance() {
        return getTotal(Transaction.TYPE_INCOME) - getTotal(Transaction.TYPE_EXPENSE);
    }

    public int getTransactionCount() {
        return transactions.size();
    }
}
