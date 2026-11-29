package ir.ac.kntu.style;

import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.ui.menu.ManagerMenuHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class ManagerMenuHandlerTest {

    @Test
    void testParsePositiveIntMethod() {
        ManagerMenuHandler handler = new ManagerMenuHandler(new java.util.Scanner(""), new Manager("MGR-001", "dgsg","dsgdfg","pass", null,true));
        int result = handler.parsePositiveInt("10", "TestField");
        assertEquals(10, result, "should be 10");
    }


}


