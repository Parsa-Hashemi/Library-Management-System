package ir.ac.kntu.exception;

public class OutstandingFineException extends RuntimeException {
    public OutstandingFineException(double fineAmount) {
        super("You have an outstanding fine of " + fineAmount
                + " Tomans. Please pay the fine first.");
    }
}
