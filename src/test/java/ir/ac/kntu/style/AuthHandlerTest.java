package ir.ac.kntu.style;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.regular.Student;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.auth.AuthHandler;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Scanner;

class AuthHandlerTest {

    @Test
    void testBlacklistedUserIdentification() {
        UserRepository repo = UserRepository.getInstance();
        RegularUser blacklistedUser = new Student("parsa","hashemi", "pass123", "Black@gmail.com","09120991488");
        blacklistedUser.setEmail("test@blacklist.com");

        repo.addToBlacklist(blacklistedUser);

        AuthHandler authHandler = new AuthHandler(new Scanner(System.in));

        boolean isBlacklisted = false;

        for (User u : repo.getBlacklistedUsers()) {
            if (u.getId().equals(blacklistedUser.getId())) {
                isBlacklisted = true;
            }
        }

        assertTrue(isBlacklisted, "The user should be identified as blacklisted");
    }
}