package ir.ac.kntu.style;
import ir.ac.kntu.model.reservation.Reservation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

class ReservationTest {

    @Test
    void testReservationExpiration() {
        Reservation expiredRes = new Reservation("Item1", "User1",
                LocalDate.now().minusDays(20), true);

        //if the test goes wrong we will get the message "the old reservation should be expired"
        assertTrue(expiredRes.isExpired(), "the old reservation should be expired ");
        assertEquals("Expired", expiredRes.getStatus());
    }
}