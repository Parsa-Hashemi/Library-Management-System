package ir.ac.kntu.style;

import ir.ac.kntu.ui.utils.Validator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ValidatorTest {
    @Test
    void testIsValidISBN_ValidInput() {
        assertTrue(Validator.isValidISBN("9781234567890"), "ISBN starting with 978 should be valid");
    }

    @Test
    void testIsValidISBN_InvalidInput() {
        assertFalse(Validator.isValidISBN("1234567890"), "ISBN starting with 123 should be invalid");
    }

    @Test
    void testIsValidISBN_NullInput() {
        assertFalse(Validator.isValidISBN(null), "Null should be invalid");
    }
    @Test
    void testPasswordValidation() {
        assertTrue(Validator.isValidPassword("Pass1234!"));
        assertFalse(Validator.isValidPassword("pass1234"));
        assertFalse(Validator.isValidPassword("P1234!"));
    }

    @Test
    void testEmailValidation() {
        assertTrue(Validator.isValidEmail("test@example.com"));
        assertFalse(Validator.isValidEmail("test@example"));
        assertFalse(Validator.isValidEmail("test.com"));
    }

    @Test
    void testISBNValidation() {
        assertTrue(Validator.isValidISBN("9781234567890"));
        assertFalse(Validator.isValidISBN("1234567890123"));
    }

    @Test
    void testYearValidation() {
        assertTrue(Validator.isValidPublishYear(2025));
        assertFalse(Validator.isValidPublishYear(1300));
        assertFalse(Validator.isValidPublishYear(3000));
    }

    @Test
    void testCategoryValidation() {
        assertTrue(Validator.isCategory("COMPUTER"));
        assertFalse(Validator.isCategory("INVALID_CATEGORY"));
    }

    @Test
    void testItemPatterns() {
        assertTrue(Validator.isEbookPattern("EBK-12345678"));
        assertFalse(Validator.isEbookPattern("BOK-12345678"));
        assertTrue(Validator.isBookPattern("BOK-12345678"));
    }
}
