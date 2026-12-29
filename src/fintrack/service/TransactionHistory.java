package fintrack.service;

import fintrack.exception.TransactionNotFoundException;
import fintrack.model.Transaction;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Transaction History module: view, search, filter and sort. */
public class TransactionHistory {
    private final FinanceManager fm;

    public TransactionHistory(FinanceManager fm) {
        this.fm = fm;
    }

    public void showAll() {
        List<Transaction> list = fm.getAllTransactions();
        list.sort(Comparator.comparing(Transaction::getId));
        print("ALL TRANSACTIONS", list);
    }

    public void searchById(int id) {
        try {
            Transaction t = fm.findById(id);
            System.out.println("\n" + Transaction.header());
            System.out.println(t);
        } catch (TransactionNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    public void filterByCategory(String categoryName) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : fm.getAllTransactions()) {
            if (t.getCategoryName().equalsIgnoreCase(categoryName.trim())) result.add(t);
        }
        print("CATEGORY: " + categoryName, result);
    }

    public void filterByDate(LocalDate date) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : fm.getAllTransactions()) {
            if (t.getDate().equals(date)) result.add(t);
        }
        print("DATE: " + date, result);
    }

    public void sortByAmount(boolean ascending) {
        List<Transaction> list = fm.getAllTransactions();
        Comparator<Transaction> c = Comparator.comparingDouble(Transaction::getAmount);
        list.sort(ascending ? c : c.reversed());
        print("SORTED BY AMOUNT (" + (ascending ? "low to high" : "high to low") + ")", list);
    }

    public void sortByDate(boolean ascending) {
        List<Transaction> list = fm.getAllTransactions();
        Comparator<Transaction> c = Comparator.comparing(Transaction::getDate).thenComparing(Transaction::getId);
        list.sort(ascending ? c : c.reversed());
        print("SORTED BY DATE (" + (ascending ? "oldest first" : "newest first") + ")", list);
    }

    private void print(String title, List<Transaction> list) {
        System.out.println("\n--- " + title + " ---");
        if (list.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println(Transaction.header());
        for (Transaction t : list) System.out.println(t);
        System.out.println(list.size() + " transaction(s).");
    }
}
