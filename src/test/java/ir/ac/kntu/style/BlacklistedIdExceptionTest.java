package ir.ac.kntu.style;
import ir.ac.kntu.exception.BlacklistedIdException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BlacklistedIdExceptionTest {

    @Test
    void testBlacklistedIdExceptionMessage() {
        String message = "This ID is blacklisted!";

        BlacklistedIdException exception = assertThrows(BlacklistedIdException.class, () -> {
            throw new BlacklistedIdException(message);
        });

        assertEquals(message, exception.getMessage());
    }
}