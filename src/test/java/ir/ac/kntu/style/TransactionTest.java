package ir.ac.kntu.style;
import ir.ac.kntu.model.finance.Transaction;
import ir.ac.kntu.model.finance.TransactionType;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;


public class TransactionTest {
    @Test
    void testToShortString_Deposit() {
        Transaction t = new Transaction(TransactionType.DEPOSIT, 500.0, "Bonus", "Paying fine", LocalDateTime.now());

        assertEquals("Bonus: +500.0", t.toShortString());
    }

    @Test
    void testToShortString_Deduction() {
        Transaction t = new Transaction(TransactionType.DEDUCTION, 200.0, "Tax", "Annual tax", LocalDateTime.now());

        assertEquals("Tax: -200.0", t.toShortString());
    }

    @Test
    void testTransactionDetails() {
        LocalDateTime now = LocalDateTime.now();
        Transaction t = new Transaction(TransactionType.DEPOSIT, 100.0, "Msg", "Reason", now);

        assertEquals(TransactionType.DEPOSIT, t.getType());
        assertEquals(100.0, t.getAmount());
        assertEquals("Msg", t.getShortMessage());
        assertEquals("Reason", t.getReason());
        assertEquals(now, t.getTimeDate());
    }
}
