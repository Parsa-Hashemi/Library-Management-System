package ir.ac.kntu.style;
import ir.ac.kntu.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.reservation.Reservation;
import ir.ac.kntu.exception.DuplicateDataException;
import java.time.LocalDate;

class ReservationRepositoryTest {

    @Test
    void testAddReservationLimits() {
        ReservationRepository repo = ReservationRepository.getInstance();
        String userId = "User1";

        // 1. Adding valid reservations
        try {
            for (int i = 0; i < 3; i++) {
                repo.addReservation(new Reservation("Item" + i, userId, LocalDate.now(), true));
            }
        } catch (DuplicateDataException e) {
            fail("Should not have thrown exception for valid additions");
        }

        // 2. Testing duplicate reservation (same item)
        Reservation duplicate = new Reservation("Item0", userId, LocalDate.now(), true);
        assertThrows(DuplicateDataException.class, () -> repo.addReservation(duplicate),
                "Should throw exception when user tries to reserve the same item again");
    }
}