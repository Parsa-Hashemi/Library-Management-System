package ir.ac.kntu.exception;

public class WeakPasswordException extends InvalidInputException {
    public WeakPasswordException(String message) {
        super(message);
    }
}
