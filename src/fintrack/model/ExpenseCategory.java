package fintrack.model;

import fintrack.exception.InvalidInputException;

public enum ExpenseCategory implements Category {
    FOOD("Food"),
    TRAVEL("Travel"),
    SHOPPING("Shopping"),
    EDUCATION("Education"),
    BILLS("Bills"),
    ENTERTAINMENT("Entertainment"),
    HEALTHCARE("Healthcare"),
    OTHERS("Others");

    private final String displayName;

    ExpenseCategory(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    public static ExpenseCategory fromChoice(int choice) throws InvalidInputException {
        ExpenseCategory[] all = values();
        if (choice < 1 || choice > all.length) {
            throw new InvalidInputException("Invalid expense category choice: " + choice);
        }
        return all[choice - 1];
    }

    public static void printMenu() {
        ExpenseCategory[] all = values();
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i].displayName);
        }
    }
}
