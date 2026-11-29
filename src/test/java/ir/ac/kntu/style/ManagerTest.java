package ir.ac.kntu.style;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ManagerTest {
    @Test
    void testManagerSupporterOperations() {
        Manager manager = new Manager("MGR-001", "Ali", "Alavi", "Pass123",null,true);

        Manager.SupporterInfo sup=new Manager.SupporterInfo("SUP-001", "Sara", "Saravi", "SupPass123!", Set.of(Department.BOOK_REQUEST));
        boolean isAdded = manager.createAndAddSupporter(sup);

        assertTrue(isAdded);

        boolean found = false;
        for (Supporter supporter : UserRepository.getInstance().getSupporters()) {
            if (supporter.getId().equals("SUP-001")) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Supporter should be found in the repository");
    }

    @Test
    void testManagerRole() {
        Manager manager = new Manager("MGR-001", "Ali", "Alavi", "Pass123",null,true);
        assertEquals("Manager", manager.getUserRole());
    }
}
