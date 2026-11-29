package ir.ac.kntu.style;
import ir.ac.kntu.model.users.regular.Student;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class StudentTest {
    @Test
    void testStudentBorrowLimit() {
        Student student = new Student("Mohammad", "Mohammadi", "Pass123", "mohammad@kntu.ac.ir", "09120000000");
        assertEquals(10, student.getMaxBorrowLimit());
    }

    @Test
    void testStudentRole() {
        Student student = new Student("Mohammad", "Mohammadi", "Pass123", "mohammad@kntu.ac.ir", "09120000000");
        assertEquals("Student", student.getUserRole());
    }

    @Test
    void testStudentInitialization() {
        Student student = new Student("Sara", "Saravi", "Pass456", "sara@kntu.ac.ir", "09121111111");
        assertNotNull(student.getId());
        assertEquals("Sara", student.getFirstName());
        assertEquals("Saravi", student.getLastName());
    }
}
