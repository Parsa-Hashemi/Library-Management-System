package ir.ac.kntu.style;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.users.staff.Supporter;

class StaffMenuHandlerTest {

    @Test
    void testSupporterDepartmentFiltering() {
        Supporter supporter = new Supporter("SUP-001", "Ali", "Rezaei", "pass123");
        supporter.setManagedDepartments(Set.of(Department.TECHNICAL_ISSUE, Department.FINANCIAL));

        List<Department> deptList = new ArrayList<>(supporter.getManagedDepartments());

        boolean foundAdmin = false;
        for (int i = 0; i < deptList.size(); i++) {
            if (deptList.get(i) == Department.TECHNICAL_ISSUE) {
                foundAdmin = true;
            }
        }

        assertTrue(foundAdmin, "Supporter should have access to ADMIN department");
        assertEquals(2, deptList.size(), "Supporter should manage exactly 2 departments");
    }
}