package ir.ac.kntu.style;

import ir.ac.kntu.exception.AccessDeniedException;
import ir.ac.kntu.model.items.Book;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.reservation.Reservation;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.regular.Student;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.repository.ReservationRepository;
import ir.ac.kntu.service.system.SystemSettings;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationQueueTest {

    @Test
    void firstUserHasBorrowingPriority() {
        RegularUser firstUser = createUser("09120000001");
        RegularUser secondUser = createUser("09120000002");
        Book item = createUnavailableBook("QUEUE-FIRST");
        addQueue(item, firstUser, secondUser, null);

        item.addCopiesAvailable(1);
        ReservationRepository repository =
                ReservationRepository.getInstance();
        repository.refreshQueue(item.getId());

        assertTrue(repository.canUserBorrow(
                item.getId(), firstUser.getId()
        ));
        assertFalse(repository.canUserBorrow(
                item.getId(), secondUser.getId()
        ));
        assertThrows(
                AccessDeniedException.class,
                () -> secondUser.loanItem(item.getId())
        );

        firstUser.loanItem(item.getId());
        assertEquals(0, item.getCopiesAvailable());
    }

    @Test
    void secondUserGetsPriorityAfterFirstExpires() {
        int oldValidity = setValidityDays(3);
        try {
            RegularUser firstUser = createUser("09120000003");
            RegularUser secondUser = createUser("09120000004");
            Book item = createUnavailableBook("QUEUE-SECOND");
            LocalDate oldStart = LocalDate.now().minusDays(4);
            addQueue(item, firstUser, secondUser, oldStart);

            item.addCopiesAvailable(1);
            ReservationRepository repository =
                    ReservationRepository.getInstance();
            repository.refreshQueue(item.getId());

            assertFalse(repository.canUserBorrow(
                    item.getId(), firstUser.getId()
            ));
            assertTrue(repository.canUserBorrow(
                    item.getId(), secondUser.getId()
            ));
        } finally {
            setValidityDays(oldValidity);
        }
    }

    @Test
    void itemBecomesPublicAfterQueueExpires() {
        int oldValidity = setValidityDays(3);
        try {
            RegularUser firstUser = createUser("09120000005");
            RegularUser secondUser = createUser("09120000006");
            Book item = createUnavailableBook("QUEUE-PUBLIC");
            LocalDate oldStart = LocalDate.now().minusDays(10);
            addQueue(item, firstUser, secondUser, oldStart);

            item.addCopiesAvailable(1);
            ReservationRepository repository =
                    ReservationRepository.getInstance();
            repository.refreshQueue(item.getId());

            assertTrue(repository.canUserBorrow(
                    item.getId(), "USER-WITHOUT-RESERVATION"
            ));
        } finally {
            setValidityDays(oldValidity);
        }
    }

    @Test
    void anotherUserCanJoinAnActiveQueue() {
        RegularUser firstUser = createUser("09120000007");
        RegularUser nextUser = createUser("09120000008");
        Book item = createUnavailableBook("QUEUE-JOIN");
        ReservationRepository repository =
                ReservationRepository.getInstance();

        repository.addReservation(new Reservation(
                item.getId(), firstUser.getId(),
                LocalDate.now(), true, null
        ));
        item.addCopiesAvailable(1);
        repository.refreshQueue(item.getId());

        assertTrue(repository.canUserReserve(
                item.getId(), nextUser.getId()
        ));
        repository.addReservation(new Reservation(
                item.getId(), nextUser.getId(),
                LocalDate.now(), true, null
        ));
        assertFalse(repository.canUserBorrow(
                item.getId(), nextUser.getId()
        ));
        assertFalse(repository.canUserReserve(
                item.getId(), nextUser.getId()
        ));
    }

    private RegularUser createUser(String phoneNumber) {
        return new Student(
                "Test", "User", "Password1!",
                "test@example.com", phoneNumber
        );
    }

    private Book createUnavailableBook(String itemId) {
        Book item = new Book(
                itemId, 0, "Queue Test Book", 2026,
                Category.COMPUTER, 200, "Author",
                "9781234567890", null, 1
        );
        ItemRepository.getInstance().addItem(item);
        return item;
    }

    private void addQueue(
            Book item, RegularUser firstUser,
            RegularUser secondUser, LocalDate firstPriorityStart
    ) {
        ReservationRepository repository =
                ReservationRepository.getInstance();
        repository.addReservation(new Reservation(
                item.getId(), firstUser.getId(),
                LocalDate.now().minusDays(2), true,
                firstPriorityStart
        ));
        repository.addReservation(new Reservation(
                item.getId(), secondUser.getId(),
                LocalDate.now().minusDays(1), true, null
        ));
    }

    private int setValidityDays(int days) {
        SystemSettings settings = SystemSettings.getInstance();
        int oldValue = settings.getReservationValidityDays();
        settings.setReservationValidityDays(days);
        return oldValue;
    }
}
