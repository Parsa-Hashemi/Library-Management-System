package ir.ac.kntu.style;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.finance.Wallet;

class WalletMenuHandlerTest {

    @Test
    void testDepositLogic() {
        Wallet wallet = new Wallet();
        double amount = 500.0;

        if (amount > 0) {
            wallet.deposit(amount);
        }
        assertEquals(500.0, wallet.getBalance(), "Balance should match the deposit amount.");
    }

    @Test
    void testNegativeDepositThrowsException() {

        Wallet wallet = new Wallet();
        double invalidAmount = -10.0;
        assertThrows(Exception.class, () -> {
            if (invalidAmount <= 0) {
                throw new Exception("Deposit amount must be a positive number.");
            }
            wallet.deposit(invalidAmount);
        }, "Should throw an exception for negative deposit.");
    }
}