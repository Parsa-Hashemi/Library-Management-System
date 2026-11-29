package ir.ac.kntu.style;
import ir.ac.kntu.exception.AlreadyBorrowedException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AlreadyBorrowedExceptionTest {

    @Test
    void testExceptionMessage() {
        String message = "This item is already borrowed!";

        AlreadyBorrowedException exception = assertThrows(AlreadyBorrowedException.class, () -> {
            throw new AlreadyBorrowedException(message);
        });

        assertEquals(message, exception.getMessage());
    }
}