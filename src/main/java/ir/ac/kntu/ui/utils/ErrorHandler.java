package ir.ac.kntu.ui.utils;

public class ErrorHandler {

    // Static because we want to use them without making an object!
    public static final String INVALID_EMAIL = "[Error]: Invalid email format.";
    public static final String INVALID_PHONE = "[Error]: Invalid phone number format. It must start with 0, 98, or +98 followed by 9 digits.";
    public static final String INVALID_MEMBER_ID = "[Error]: Invalid member ID format. Expected format: (FAC|STU|GST)-XXXXXX.";
    public static final String INVALID_ITEM_ID = "[Error]: Invalid item ID format. Expected format: (EBK|MAG|BOK|AUD)-XXXXXXXX.";
    public static final String INVALID_PUBLISH_YEAR = "[Error]: Invalid publish year. It must be a 4-digit number between 1450 and the current year.";
    public static final String INVALID_URL = "[Error]: Invalid URL format. It must start with https://.";
    public static final String INVALID_PASSWORD = "[Error]: Weak password. It must be at least 8 characters long and include uppercase, lowercase, a number, and a special character.";
    public static final String INVALID_ISBN = "[Error]: Invalid ISBN-13 format. It must start with 978 or 979 followed by 10 digits.";
    public static final String INVALID_ISSN = "[Error]: Invalid ISSN format. Expected format: XXXX-XXX[0-9X].";
    public static final String INVALID_FIRSTNAME="[Error]: Invalid form of First name.";
    public static final String INVALID_LASTNAME="[Error]: Invalid form of Last name.";
    public static final String INVALID_NARRATOR_NAME="[Error]: Invalid form of Narrator name.";
    public static final String INVALID_AUTHOR_NAME="[Error]: Invalid form of Author name.";
    public static final String ITEM_NOT_FOUND = "[Error]: Item not found.";
    public static final String MEMBER_NOT_FOUND = "[Error]: Member not found.";
    public static final String INVALID_INPUT = "[Error]: Invalid input provided.";
    public static final String DUPLICATE_USER="[Error]: A person has already registered with this email or phone number.";
    public static final String INVALID_CATEGORY = "[Error]: INVALID_CATEGORY. You must select from: COMPUTER, SCIENCE, HISTORY, FICTION, ENGINEERING, PHYSICS, SPORTS, TECHNOLOGY.";
    public static final String INVALID_PUBLICATION_FREQUENCY = "[Error]: INVALID_PUBLICATION_FREQUENCY. You must select from: WEEKLY, MONTHLY, YEARLY.";
    public static final String INVALID_EBOOK_FORMAT = "[Error]: INVALID_EBOOK_FORMAT. You must select from: EPUB, PDF.";
    public static final String INVALID_AUDIOBOOK_FORMAT = "[Error]: INVALID_AUDIOBOOK_FORMAT. You must select from: AAC, MP3.";
    public static final String DUPLICATE_USER_SUPPORTER = "[Error]: There is another supporter with this ID";
    public static final String SUPPORTER_ID = "[Error]: Invalid supporter ID format. Expected format: (SUP)-XXXX.";
    public static final String MANAGER_ID = "[Error]: Invalid manager ID format. Expected format: (MGR)-XXXX.";
    public static final String MEMBER_DELETED = "[Error]: The user has been deleted by the Manager.";
    public static final String MEMBER_ROLE = "[Error]: The role is not valid.";

    private ErrorHandler(){
    }

    public static void printError(String errorMessage) {
        System.out.println(ConsoleColors.RED +errorMessage+ConsoleColors.RESET);
    }

}
