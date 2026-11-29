package ir.ac.kntu.style;
import ir.ac.kntu.model.users.regular.Student;
import ir.ac.kntu.repository.UserRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.staff.Supporter;

class UserRepositoryTest {

    @Test
    void testUserManagementAndBlacklist() {
        UserRepository repo = UserRepository.getInstance();
        RegularUser user = new Student("parsa","hashemi","pass","email","09120991488");

        // 1. Test adding a user
        repo.addRegularUser(user);
        assertTrue(repo.getRegularUsers().contains(user), "User should be added to regularUsers list");

        // 2. Test removal and blacklisting
        repo.removeRegularUser(user);
        assertFalse(user.isActive(), "User should be set to inactive after removal");
        assertTrue(repo.getBlacklistedUsers().contains(user), "User should be added to the blacklist after removal");

        // 3. Test blacklist check
        assertTrue(repo.isIdBlacklisted(user.getId()), "User ID should be flagged as blacklisted");
    }
}
