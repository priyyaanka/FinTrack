package fintrack.model;

import fintrack.exception.InvalidInputException;

public enum IncomeCategory implements Category {
    POCKET_MONEY("Pocket Money"),
    SALARY("Salary"),
    FREELANCING("Freelancing"),
    GIFTS("Gifts"),
    OTHERS("Others");

    private final String displayName;

    IncomeCategory(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    /** Converts a menu number (1..n) into a category. */
    public static IncomeCategory fromChoice(int choice) throws InvalidInputException {
        IncomeCategory[] all = values();
        if (choice < 1 || choice > all.length) {
            throw new InvalidInputException("Invalid income category choice: " + choice);
        }
        return all[choice - 1];
    }

    public static void printMenu() {
        IncomeCategory[] all = values();
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i].displayName);
        }
    }
}
