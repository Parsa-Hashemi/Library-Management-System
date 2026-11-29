package ir.ac.kntu.style;

import ir.ac.kntu.model.users.regular.Student;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.service.loan.LoanService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.items.Book;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.users.regular.RegularUser;

class LoanServiceTest {

    @Test
    void testLoanItemSuccessful() {
        RegularUser user = new Student("parsa", "hashemi", "pass","email","09120994433");
        Book book = new Book("B1", 5, "Java", 2026, Category.COMPUTER, 300, "Author", "9789999999992", null, 5);
        ItemRepository.getInstance().addItem(book);

        LoanService.loanItem(user, "B1");

        assertEquals(4, book.getCopiesAvailable(), "Copies should be reduced by 1");

        boolean foundInBorrowed = false;
        for (String id : user.getBorrowedItemIds()) {
            if (id.equals("B1")) {
                foundInBorrowed = true;
                break;
            }
        }
        assertTrue(foundInBorrowed, "Item ID should be in user's borrowed list");
    }
}