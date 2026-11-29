package ir.ac.kntu.style;
import ir.ac.kntu.exception.AccessDeniedException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccessDeniedExceptionTest {

    @Test
    void testExceptionMessage() {
        String errorMessage = "You do not have permission!";

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            throw new AccessDeniedException(errorMessage);
        });

        assertEquals(errorMessage, exception.getMessage());
    }
}