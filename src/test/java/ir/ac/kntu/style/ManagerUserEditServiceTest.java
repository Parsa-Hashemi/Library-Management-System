package ir.ac.kntu.style;

import ir.ac.kntu.model.users.regular.Guest;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.regular.Student;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.system.UserService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManagerUserEditServiceTest {
    @Test
    void changesGuestToStudentWhenIdPrefixChanges() {
        UserRepository repository = UserRepository.getInstance();
        Guest guest = new Guest(
                "Nilo", "Hashemi", "Valid123!",
                "type-change@example.com", "09123334444"
        );
        guest.setId("GST-900001");
        guest.getWallet().deposit(5000);
        guest.setActive(false);
        repository.addRegularUser(guest);
        repository.addToBlacklist(guest);

        UserService.changeRegularUserId(guest, "STU-900001");

        RegularUser changedUser = UserService.findById(
                repository.getRegularUsers(), "STU-900001"
        );
        assertTrue(changedUser instanceof Student);
        assertEquals("Student", changedUser.getUserRole());
        assertEquals(10, changedUser.getMaxBorrowLimit());
        assertEquals(5000, changedUser.getWallet().getBalance());
        assertFalse(changedUser.isActive());
        assertTrue(repository.getBlacklistedUsers().contains(changedUser));
        assertFalse(repository.getRegularUsers().contains(guest));
    }

    @Test
    void detectsDuplicateEmailAndEquivalentPhoneFormat() {
        UserRepository repository = UserRepository.getInstance();
        Student firstUser = new Student(
                "Parsa", "Hashemi", "Valid123!",
                "unique-contact@example.com", "+989121112222"
        );
        firstUser.setId("STU-900002");
        repository.addRegularUser(firstUser);

        Guest secondUser = new Guest(
                "Sara", "Ahmadi", "Valid123!",
                "second-contact@example.com", "09125556666"
        );
        secondUser.setId("GST-900003");
        repository.addRegularUser(secondUser);

        assertTrue(UserService.isEmailUsedByAnotherUser(
                "UNIQUE-CONTACT@example.com", secondUser
        ));
        assertTrue(UserService.isPhoneUsedByAnotherUser(
                "09121112222", secondUser
        ));
    }
}
