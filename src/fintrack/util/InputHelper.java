package fintrack.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * All keyboard input goes through here. Every method keeps asking until the
 * user types a valid value, so the program never crashes on bad input.
 * Demonstrates: exception handling, method overloading.
 */
public class InputHelper {
    private static final Scanner SC = new Scanner(System.in);

    private InputHelper() { }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) {            // input ended (e.g. Ctrl+D)
            System.out.println("\nInput closed. Exiting.");
            System.exit(0);
        }
        return SC.nextLine().trim();
    }

    // ---- integers ----
    public static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    public static int readInt(String prompt, int defaultValue) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) return defaultValue;
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    // ---- amounts (must be > 0) ----
    public static double readPositiveDouble(String prompt) {
        while (true) {
            try {
                double v = Double.parseDouble(readLine(prompt).replace(",", ""));
                if (v > 0 && !Double.isInfinite(v)) return v;
                System.out.println("  Amount must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    public static double readPositiveDouble(String prompt, double defaultValue) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) return defaultValue;
            try {
                double v = Double.parseDouble(s.replace(",", ""));
                if (v > 0 && !Double.isInfinite(v)) return v;
                System.out.println("  Amount must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    // ---- dates (yyyy-MM-dd) ----
    public static LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readLine(prompt));
            } catch (DateTimeParseException e) {
                System.out.println("  Use the format yyyy-MM-dd, e.g. 2026-11-20.");
            }
        }
    }

    public static LocalDate readDate(String prompt, LocalDate defaultValue) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) return defaultValue;
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("  Use the format yyyy-MM-dd, e.g. 2026-11-20.");
            }
        }
    }

    // ---- text ----
    public static String readString(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (!s.isEmpty()) return s;
            System.out.println("  This cannot be empty.");
        }
    }

    public static String readString(String prompt, String defaultValue) {
        String s = readLine(prompt);
        return s.isEmpty() ? defaultValue : s;
    }

    public static boolean confirm(String prompt) {
        String s = readLine(prompt + " (y/n): ");
        return s.equalsIgnoreCase("y") || s.equalsIgnoreCase("yes");
    }
}
