package ir.ac.kntu.style;
import ir.ac.kntu.exception.AuthenticationException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthenticationExceptionTest {

    @Test
    void testAuthenticationExceptionMessage() {
        String message = "Authentication failed!";

        AuthenticationException exception = assertThrows(AuthenticationException.class, () -> {
            throw new AuthenticationException(message);
        });

        assertEquals(message, exception.getMessage());
    }
}