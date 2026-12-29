package fintrack.exception;

/** Thrown when the user gives an invalid value (bad amount, date, category...). */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
