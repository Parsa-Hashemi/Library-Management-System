package ir.ac.kntu.style;
import ir.ac.kntu.model.users.regular.Faculty;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FacultyTest {
    @Test
    void testFacultyBorrowLimit() {
        Faculty faculty = new Faculty("Dr. Alavi", "Alavi", "Pass123", "alavi@kntu.ac.ir", "09120000000");
        assertEquals(15, faculty.getMaxBorrowLimit());
    }

    @Test
    void testFacultyRole() {
        Faculty faculty = new Faculty("Dr. Alavi", "Alavi", "Pass123", "alavi@kntu.ac.ir", "09120000000");
        assertEquals("Faculty", faculty.getUserRole());
    }

    @Test
    void testFacultyInitialization() {
        Faculty faculty = new Faculty("Dr. Ahmadi", "Ahmadi", "Pass456", "ahmadi@kntu.ac.ir", "09121111111");

        assertNotNull(faculty.getId());
        assertEquals("Dr. Ahmadi", faculty.getFirstName());
    }

}
