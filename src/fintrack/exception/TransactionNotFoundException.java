package fintrack.exception;

/** Thrown when a transaction ID does not exist. */
public class TransactionNotFoundException extends Exception {
    public TransactionNotFoundException(int id) {
        super("No transaction found with ID " + id);
    }
}
