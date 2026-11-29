package ir.ac.kntu.style;
import ir.ac.kntu.model.users.regular.Guest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GuestTest {
    @Test
    void testGuestBorrowLimit() {
        Guest guest = new Guest("Ali", "Alavi", "Pass123", "ali@test.com", "09120000000");
        assertEquals(2, guest.getMaxBorrowLimit());
    }

    @Test
    void testGuestRole() {
        Guest guest = new Guest("Ali", "Alavi", "Pass123", "ali@test.com", "09120000000");
        assertEquals("Guest", guest.getUserRole());
    }

    @Test
    void testGuestInitialization() {
        Guest guest = new Guest("Reza", "Rezayi", "Pass456", "reza@test.com", "09121111111");

        assertNotNull(guest.getId());
        assertEquals("Reza", guest.getFirstName());
        assertEquals("Rezayi", guest.getLastName());
    }
}
