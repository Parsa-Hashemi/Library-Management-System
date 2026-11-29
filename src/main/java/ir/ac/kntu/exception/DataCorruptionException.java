package ir.ac.kntu.exception;

public class DataCorruptionException extends RuntimeException {
    public DataCorruptionException(String message) {
        super(message);
    }
}
