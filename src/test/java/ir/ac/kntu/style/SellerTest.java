package ir.ac.kntu.style;
import ir.ac.kntu.model.users.seller.Seller;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SellerProfileTest {

    @Test
    void testSellerInformation() {
        // 1. Initialize the seller
        Seller seller = new Seller("Seller101", "mySecretPass!", "KNTU Books");

        // 2. Verify basic information
        assertEquals("Seller101", seller.getId(), "The user ID should match the provided value");
        assertEquals("KNTU Books", seller.getCompanyName(), "The company name should match the provided value");
        assertEquals("Seller", seller.getUserRole(), "The user role must be 'Seller'");

        // 3. Verify initial state (empty item list)
        assertTrue(seller.getMyItemIds().isEmpty(), "A new seller should not have any items initially");
    }
}