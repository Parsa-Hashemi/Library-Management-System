package ir.ac.kntu.exception;

public class BlacklistedIdException extends RuntimeException {
    public BlacklistedIdException(String message) {
        super(message);
    }
}
