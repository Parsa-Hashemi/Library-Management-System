package ir.ac.kntu.ui.utils;

import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.MessageStatus;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.service.system.SystemSettings;

import java.time.LocalDate;

public class UIArt {
    private static final String STARS_LINE = "***************************************************";
    private static final String STARS_LINE_NL = "***************************************************\n";
    private static final String EQUALS_LINE_LONG = "===================================================";
    private static final String EQUALS_LINE_LONG_NL = "===================================================\n";
    private static final String EQUALS_LINE_SHORT = "================================================";
    private static final String DASH_LINE_LONG = "---------------------------------------------------";
    private static final String DASH_LINE_LONG_NL = "---------------------------------------------------\n";
    private static final String DASH_LINE_SHORT = "------------------------------------------------";

    private static final String BACK_COMMAND = "'back'";
    private static final String BACK_PROMPT_RETURN = " at any prompt to return)";
    private static final String TYPE_KEYWORD = "(Type ";
    private static final String BACK_PROMPT_RETURN_NL = " at any prompt to return)\n";
    private static final String SPACES_16 = "                ";
    private static final String SPACES_3 = "   ";
    private static final String SPACES_15 = "               ";
    private static final String PORTAL_OPTION_1_2 = "Select an option (1-2): ";

    private static final String PIPE_PREFIX = "|";
    private static final String MENU_LEFT_PAD = PIPE_PREFIX + SPACES_16;
    private static final String BANNER_START = "--- [ ";
    private static final String BANNER_END = " ] ---\n";
    private static final String BACKTODASH="5. Back to Dashboard";

    private UIArt() {
    }

    public static final String WELCOME_BANNER =
            ConsoleColors.CYAN + STARS_LINE_NL +
                    "* *\n" +
                    "* " + ConsoleColors.WHITE_BOLD + "Welcome to KNTU Central Library System" + ConsoleColors.CYAN + "     *\n" +
                    "* " + ConsoleColors.CYAN_BOLD + "[2026-2027]" + ConsoleColors.CYAN + "                                     *\n" +
                    "* *\n" +
                    STARS_LINE + ConsoleColors.RESET;

    public static final String PORTAL_MENU =
            "\n" + ConsoleColors.CYAN + "+-------------------------------------------------+\n" +
                    MENU_LEFT_PAD + ConsoleColors.WHITE_BOLD + "MAIN PORTAL SELECTION" + ConsoleColors.CYAN + "            |\n" +
                    "+-------------------------------------------------+\n" + ConsoleColors.CYAN +
                    " 1. Member Portal (Students / Faculty / Guests)\n" +
                    " 2. Staff Portal  (Admin / Supporter)\n" +
                    " 3. Seller Portal\n"+
                    " 4. Exit System\n" +
                    DASH_LINE_LONG_NL +"\n"+ ConsoleColors.RESET +
                    ConsoleColors.CYAN_BOLD + " Please select your portal (1-4): " + ConsoleColors.RESET;

    public static final String LOGIN_BANNER =
            "\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG_NL +
                    "|                 " + ConsoleColors.WHITE_BOLD + "MEMBER LOGIN PORTAL" + ConsoleColors.CYAN + "             |\n" +
                    EQUALS_LINE_LONG_NL + ConsoleColors.CYAN +
                    " Please provide your credentials below.\n" +
                    " " + TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + BACK_PROMPT_RETURN_NL +
                    DASH_LINE_LONG_NL + ConsoleColors.RESET;

    public static final String MEMBER_MENU =
            "\n" + ConsoleColors.CYAN + BANNER_START + ConsoleColors.WHITE_BOLD + "Member Portal - Access" + ConsoleColors.CYAN + BANNER_END + ConsoleColors.CYAN +
                    "1. Login to Existing Account\n" +
                    "2. Register New Account\n" +
                    "3. Back to Main Portal\n" +
                    DASH_LINE_LONG_NL + ConsoleColors.RESET;

    public static void printRegularUserDashboard(String fullName, String userType) {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println(SPACES_3 + "Dashboard - " + ConsoleColors.WHITE_BOLD + fullName + ConsoleColors.CYAN + " (" + ConsoleColors.CYAN_BOLD + userType + ConsoleColors.CYAN + ")");
        System.out.println(EQUALS_LINE_LONG);
        System.out.println("1. Search Items");
        System.out.println("2. Loan Management");
        System.out.println("3. Wallet and Balance");
        System.out.println("4. Check Outstanding Fines and Debts");
        System.out.println("5. Message Support");
        System.out.println("6. Account Settings");
        System.out.println("7. Reservation Management");
        System.out.println("8. Logout");
        System.out.println(DASH_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printSimpleSearchResult(String keyword){
        System.out.println("\n" + ConsoleColors.CYAN + STARS_LINE);
        System.out.println("   Search Results for: '" + ConsoleColors.WHITE_BOLD + keyword + ConsoleColors.CYAN + "'");
        System.out.println(STARS_LINE + ConsoleColors.RESET);
    }

    public static void printAdvancedSearchResult(){
        System.out.println("\n" + ConsoleColors.CYAN + STARS_LINE);
        System.out.println(SPACES_3 + ConsoleColors.WHITE_BOLD + "Advanced Search Results");
        System.out.println("****************************************************" + ConsoleColors.RESET);
    }

    public static void printSearchItemsMenu() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println(SPACES_3 + ConsoleColors.WHITE_BOLD + "Search and Filter Menu");
        System.out.println(EQUALS_LINE_LONG);
        System.out.println("1. Simple Search (By Item Title Only)");
        System.out.println("2. Advanced Search (By Property Filters)");
        System.out.println("3. Back to Dashboard");
        System.out.println(DASH_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printSimpleSearch() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println(SPACES_3 + ConsoleColors.WHITE_BOLD + "GLOBAL SIMPLE SEARCH");
        System.out.println(SPACES_3 + TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + " to return to the search menu)");
        System.out.println(EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printAdvancedSearch() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_SHORT);
        System.out.println(SPACES_15 + ConsoleColors.WHITE_BOLD + "ADVANCED SEARCH");
        System.out.println("   Filter items by specific properties");
        System.out.println(SPACES_3 + TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + BACK_PROMPT_RETURN);
        System.out.println(EQUALS_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printItemTypeMenu() {
        System.out.println(ConsoleColors.CYAN + "\nSelect Item Type to Search:");
        System.out.println("1. All Items");
        System.out.println("2. Books Only");
        System.out.println("3. Magazines Only");
        System.out.println("4. E-Books Only");
        System.out.println("5. AudioBooks Only");
        System.out.println("6. Back to Search Menu" + ConsoleColors.RESET);
    }

    public static void printFilterForm() {
        System.out.println("\n" + ConsoleColors.CYAN + "--- Fill in the filters (Press Enter to SKIP any filter) ---" + ConsoleColors.RESET);
    }

    public static void printLoanMenu() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_SHORT);
        System.out.println(SPACES_16 + ConsoleColors.WHITE_BOLD + "LOAN MANAGEMENT");
        System.out.println(EQUALS_LINE_SHORT);
        System.out.println(TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + BACK_PROMPT_RETURN);
        System.out.println("1. Borrow Item by ID");
        System.out.println("2. Return Borrowed Item by ID");
        System.out.println("3. View My Borrowed Items List");
        System.out.println("4. Renew Item Expiry Date");
        System.out.println(BACKTODASH);
        System.out.println(EQUALS_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printLoanItem() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_SHORT);
        System.out.println("\n " + ConsoleColors.WHITE_BOLD + "Borrow Item Option" + ConsoleColors.CYAN + " ");
        System.out.println("\n" + EQUALS_LINE_SHORT);
        System.out.println(TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.RESET + BACK_PROMPT_RETURN);
    }

    public static void printReturnItem() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_SHORT);
        System.out.println(" " + ConsoleColors.WHITE_BOLD + "Return Item Option" + ConsoleColors.CYAN + " ");
        System.out.println(EQUALS_LINE_SHORT);
        System.out.println(TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.RESET + BACK_PROMPT_RETURN);
    }

    public static void printWalletMenu() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_SHORT);
        System.out.println(SPACES_16 + ConsoleColors.WHITE_BOLD + "WALLET MANAGEMENT");
        System.out.println(EQUALS_LINE_SHORT);
        System.out.println(TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + BACK_PROMPT_RETURN);
        System.out.println("1. View Current Balance");
        System.out.println("2. Deposit Money");
        System.out.println("3. View All Transactions History");
        System.out.println("4. Filter Transactions by Date");
        System.out.println(BACKTODASH);
        System.out.println(EQUALS_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printFineHeader() {
        System.out.println("\n" + ConsoleColors.RED + EQUALS_LINE_SHORT);
        System.out.println(SPACES_16 + ConsoleColors.WHITE_BOLD + "OUTSTANDING FINES & DEBTS" + ConsoleColors.RED + SPACES_16);
        System.out.println(EQUALS_LINE_SHORT + ConsoleColors.CYAN);
        System.out.println(TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + BACK_PROMPT_RETURN);
        System.out.println("Select a number to pay the fine for that specific item:\n" + ConsoleColors.RESET);
    }

    public static void printFineFooter(double totalFine) {
        System.out.println(ConsoleColors.RED + DASH_LINE_SHORT + ConsoleColors.RESET);
        System.out.println("Your Total Combined Fine: " + ConsoleColors.RED_BOLD + totalFine + ConsoleColors.RESET + " Tomans");
        System.out.println(ConsoleColors.RED + EQUALS_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printSupportSectionMenu() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_SHORT);
        System.out.println(SPACES_16 + ConsoleColors.WHITE_BOLD + "SUPPORT & MESSAGES" + ConsoleColors.CYAN + SPACES_16);
        System.out.println(EQUALS_LINE_SHORT);
        System.out.println(TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + " to return to main menu)");
        System.out.println("1. Send a New Message to Support");
        System.out.println("2. View My Sent Messages");
        System.out.println("3. View The Reply Of My Sent Messages");
        System.out.println("4. Delete a message");
        System.out.println(BACKTODASH);
        System.out.println(EQUALS_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printAccountSettingsMenu() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_SHORT);
        System.out.println(SPACES_16 + ConsoleColors.WHITE_BOLD + "ACCOUNT SETTINGS" + ConsoleColors.CYAN + SPACES_16);
        System.out.println(EQUALS_LINE_SHORT);
        System.out.println(TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + " to return to main menu)");
        System.out.println("1. Change Password");
        System.out.println("2. Update Phone Number");
        System.out.println("3. View Profile Info");
        System.out.println("4. Back to Dashboard");
        System.out.println(EQUALS_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printSignUp() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_SHORT);
        System.out.println(SPACES_16 + ConsoleColors.WHITE_BOLD + "USER REGISTRATION" + ConsoleColors.CYAN + SPACES_16);
        System.out.println(EQUALS_LINE_SHORT);
        System.out.println("Please enter your information below.");
        System.out.println(TYPE_KEYWORD + ConsoleColors.RED_BOLD + BACK_COMMAND + ConsoleColors.CYAN + " at any prompt to cancel)");
        System.out.println(DASH_LINE_SHORT + ConsoleColors.RESET);
    }

    public static void printAccountTypeMenu() {
        System.out.println(ConsoleColors.CYAN + "\nSelect your account type:");
        System.out.println("1. Student");
        System.out.println("2. Faculty");
        System.out.println("3. Guest" + ConsoleColors.RESET);
        System.out.print(ConsoleColors.CYAN_BOLD + "Enter choice (or 'back' to cancel): " + ConsoleColors.RESET);
    }

    public static final String STAFF_LOGIN_BANNER =
            "\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG_NL +
                    "|                 " + ConsoleColors.WHITE_BOLD + "STAFF LOGIN PORTAL" + ConsoleColors.CYAN + "              |\n" +
                    EQUALS_LINE_LONG_NL + ConsoleColors.CYAN +
                    " Please provide your official staff credentials.\n" +
                    DASH_LINE_LONG + ConsoleColors.RESET;

    public static final String STAFF_PORTAL_MENU =
            "\n" + ConsoleColors.CYAN + BANNER_START + ConsoleColors.WHITE_BOLD + "Staff Portal - Access" + ConsoleColors.CYAN + BANNER_END + ConsoleColors.CYAN +
                    "1. Login to Staff Account\n" +
                    "2. Back to Main Portal\n" +
                    DASH_LINE_LONG_NL + ConsoleColors.RESET +
                    ConsoleColors.CYAN_BOLD + PORTAL_OPTION_1_2 + ConsoleColors.RESET;

    public static final String SUPPORTER_DASHBOARD =
            "\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG_NL +
                    "|               " + ConsoleColors.WHITE_BOLD + "SUPPORTER DASHBOARD" + ConsoleColors.CYAN + "               |\n" +
                    EQUALS_LINE_LONG_NL + ConsoleColors.CYAN +
                    "1. Add New Item (Book, Magazine, Ebook, AudioBook)\n" +
                    "2. Manage User Requests (Filter & Reply)\n" +
                    "3. View Overdue Penalties (Highest to Lowest)\n" +
                    "4. View Recent Loans History (Top 10)\n" +
                    "5. Add New Seller\n" +
                    "6. Logout from System\n" +
                    DASH_LINE_LONG_NL + ConsoleColors.RESET;

    public static final String ADD_ITEM_MENU =
            "\n" + ConsoleColors.CYAN + BANNER_START + ConsoleColors.WHITE_BOLD + "Add New Item" + ConsoleColors.CYAN + BANNER_END + ConsoleColors.CYAN +
                    "1. Book\n" +
                    "2. Magazine\n" +
                    "3. Ebook\n" +
                    "4. AudioBook\n" +
                    "5. Back to Dashboard\n" +
                    DASH_LINE_LONG_NL + ConsoleColors.RESET +
                    ConsoleColors.CYAN_BOLD + "Select item type (or 'back'): " + ConsoleColors.RESET;

    public static final String REQUESTS_MANAGEMENT_BANNER =
            "\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG_NL +
                    "|               " + ConsoleColors.WHITE_BOLD + "REQUESTS MANAGEMENT" + ConsoleColors.CYAN + "               |\n" +
                    EQUALS_LINE_LONG_NL + ConsoleColors.CYAN +
                    "1. View All System Messages\n" +
                    "2. Filter Messages by Status (PENDING / ANSWERED)\n" +
                    "3. Filter Messages by Section (BOOK_REQUEST / TECHNICAL_ISSUE / FINANCIAL / RESERVATION)\n" +
                    "4. Back to Supporter Dashboard\n" +
                    DASH_LINE_LONG_NL + ConsoleColors.RESET;

    public static final String STATUS_FILTER_MENU =
            "\n" + ConsoleColors.CYAN + BANNER_START + "Filter by Status" + BANNER_END + ConsoleColors.CYAN +
                    "1. PENDING (Unanswered)\n" +
                    "2. ANSWERED\n" +
                    "----------------------------\n" + ConsoleColors.RESET +
                    ConsoleColors.CYAN_BOLD + PORTAL_OPTION_1_2 + ConsoleColors.RESET;

    public static final String SECTION_FILTER_MENU =
            "\n" + ConsoleColors.CYAN + BANNER_START + "Filter by Section" + BANNER_END + ConsoleColors.CYAN +
                    "1. BOOK (Book & Library items related)\n" +
                    "2. WALLET (Finance & Wallet related)\n" +
                    "----------------------------\n" + ConsoleColors.RESET +
                    ConsoleColors.CYAN_BOLD + PORTAL_OPTION_1_2 + ConsoleColors.RESET;

    public static void printActiveMessagesHeader(String title) {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println("  ACTIVE SUPPORT MESSAGES - " + ConsoleColors.WHITE_BOLD + title);
        System.out.println(EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printActiveMessagesFooter() {
        System.out.println(ConsoleColors.CYAN + EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printNoMessagesFound() {
        System.out.println(ConsoleColors.CYAN_BOLD + " No messages found matching the criteria." + ConsoleColors.RESET);
    }

    public static void printMessageRow(int index, Message msg) {
        String statusLabel = msg.getStatus() == MessageStatus.PENDING ?
                ConsoleColors.RED_BOLD + "[" + msg.getStatus() + "]" + ConsoleColors.RESET :
                ConsoleColors.CYAN_BOLD + "[" + msg.getStatus() + "]" + ConsoleColors.RESET;

        System.out.println(" [" + index + "] Date: " + msg.getDate() + " " + statusLabel);
        System.out.println("     From User ID: " + ConsoleColors.CYAN + msg.getSenderId() + ConsoleColors.RESET);
        System.out.println("     Content     : " + msg.getContent());
        if (msg.getStatus() == MessageStatus.ANSWERED) {
            System.out.println("     ↳ Response  : " + ConsoleColors.CYAN + msg.getReply() + ConsoleColors.RESET);
        } else {
            System.out.println("     ↳ Response  : (No reply yet)");
        }
        System.out.println(DASH_LINE_LONG);
    }

    public static void printPenaltiesHeader() {
        System.out.println("\n" + ConsoleColors.RED + EQUALS_LINE_LONG);
        System.out.println("|         " + ConsoleColors.WHITE_BOLD + "OVERDUE PENALTIES (HIGHEST -> LOWEST)" + ConsoleColors.RED + "   |");
        System.out.println(EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printRecentLoansHeader() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println("|             " + ConsoleColors.WHITE_BOLD + "RECENT LIBRARY LOANS HISTORY" + ConsoleColors.CYAN + "        |");
        System.out.println(EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static final String MANAGER_DASHBOARD =
            "\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG_NL +
                    "|                " + ConsoleColors.WHITE_BOLD + "MANAGER DASHBOARD" + ConsoleColors.CYAN + "                |\n" +
                    EQUALS_LINE_LONG_NL + ConsoleColors.CYAN +
                    "1. Add a New Supporter (Staff)\n" +
                    "2. View All Users & Account Statuses\n" +
                    "3. Logout from System\n" +
                    DASH_LINE_LONG_NL + ConsoleColors.RESET +
                    ConsoleColors.CYAN_BOLD + "Select an option (1-3): " + ConsoleColors.RESET;

    public static void printPenaltiesFooter() {
        System.out.println(ConsoleColors.RED + EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printNoPenaltiesFound() {
        System.out.println(ConsoleColors.CYAN + " Excellent! No users currently have active late fee penalties." + ConsoleColors.RESET);
    }

    public static void printUserPenaltyRow(int index, RegularUser user, double penalty) {
        System.out.printf(" [%d] User: %s %s\n", index, user.getFirstName(), user.getLastName());
        System.out.printf("     ID        : " + ConsoleColors.CYAN + "%s" + ConsoleColors.RESET + "\n", user.getId());
        System.out.printf("     Debt Fee  : " + ConsoleColors.RED_BOLD + "%.2f Tomans" + ConsoleColors.RESET + "\n", penalty);
        System.out.println(DASH_LINE_LONG);
    }

    public static void printRecentLoans() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println("|        " + ConsoleColors.WHITE_BOLD + "RECENT LIBRARY LOANS HISTORY (TOP 10)" + ConsoleColors.CYAN + "    |");
        System.out.println(EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printRecentLoansFooter() {
        System.out.println(ConsoleColors.CYAN + EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printNoLoansFound() {
        System.out.println(ConsoleColors.CYAN_BOLD + " No items are currently active on loan." + ConsoleColors.RESET);
    }

    public static void printLoanRow(int index, String itemId, String userId, LocalDate dueDate) {
        System.out.println(" [" + index + "] Item ID    : " + ConsoleColors.CYAN + itemId + ConsoleColors.RESET);
        System.out.println("     Borrowed By: " + userId);
        System.out.println("     Due Date   : " + ConsoleColors.RED_BOLD + dueDate + ConsoleColors.RESET);
        System.out.println(DASH_LINE_LONG);
    }

    public static final String MANAGER_DASHBOARD_BANNER =
            "\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG_NL +
                    "|                " + ConsoleColors.WHITE_BOLD + "MANAGER DASHBOARD" + ConsoleColors.CYAN + "                |\n" +
                    EQUALS_LINE_LONG_NL + ConsoleColors.CYAN +
                    "1. Manage RegularUsers And Staff(Supporters and Managers)\n" +
                    "2. View Total Library Financial Report\n" +
                    "3. View All Items\n" +
                    "4. View All Users\n" +
                    "5. View And Change System Settings\n" +
                    "6. Search In Users And Change The Parts Needed\n" +
                    "7. Logout from Manager Portal\n" +
                    DASH_LINE_LONG_NL;

    public static final String STAFF_MANAGEMENT_BANNER =
            "\n" + ConsoleColors.CYAN + BANNER_START + ConsoleColors.WHITE_BOLD + "STAFF AND REGULAR USERS MANAGEMENT SUB-MENU" + ConsoleColors.CYAN + BANNER_END + ConsoleColors.CYAN +
                    "1. Add New Supporter\n" +
                    "2. Manage Supporter Departments\n" +
                    "3. Delete a User\n" +
                    "4. Add a Manager\n" +
                    "5. Delete a Manager\n" +
                    "6. Reactivate a User\n" +
                    "7. Back to Manager Dashboard\n" +
                    "--------------------------------------\n";

    public static void printFinancialReport() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println("|         " + ConsoleColors.WHITE_BOLD + "TOTAL LIBRARY FINANCIAL REPORT" + ConsoleColors.CYAN + "          |");
        System.out.println(EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printListOfAllUsers() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println(SPACES_16 + ConsoleColors.WHITE_BOLD + "LIST OF ALL USERS" + ConsoleColors.CYAN + SPACES_16);
        System.out.println(EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printListOfAllItems() {
        System.out.println("\n" + ConsoleColors.CYAN + EQUALS_LINE_LONG);
        System.out.println(SPACES_16 + ConsoleColors.WHITE_BOLD + "LIST OF ALL ITEMS" + ConsoleColors.CYAN + SPACES_16);
        System.out.println(EQUALS_LINE_LONG + ConsoleColors.RESET);
    }

    public static void printLoginSeller() {
        System.out.println(ConsoleColors.BLUE_BOLD + "\n=== Seller Login Panel ===" + ConsoleColors.RESET);
    }

    public static void printSellerMenu(Seller currentSeller){
        System.out.println("\n" + ConsoleColors.BLUE_BOLD + "=== Seller Panel: " + currentSeller.getCompanyName() + " ===" + ConsoleColors.RESET);
        System.out.println("1. View My Profile Information");
        System.out.println("2. View All My Submitted Items");
        System.out.println("3. Generate My Performance HTML Report");
        System.out.println("4. View Wallet Balance");
        System.out.println("5. Logout");
    }

    public static void printReservationMenu(){
        System.out.println("\n"+ConsoleColors.BLUE_BOLD+"=== Reservation Menu ==="+ ConsoleColors.RESET);
        System.out.println("1. Reserve an Item");
        System.out.println("2. View All My Reservations");
        System.out.println("3. Cancel a Reservation");
        System.out.println("4. Back");
    }

    public static void printSystemSettingsMenu(){
        SystemSettings settings = SystemSettings.getInstance();
        System.out.println("\n--- [ System Settings ] ---");
        System.out.println("1. Max Loan Days: " + settings.getMaxLoanDays());
        System.out.println("2. Late Fee Per Day: " + settings.getLateFeePerDay());
        System.out.println("3. Reservation Validity Days: " + settings.getReservationValidityDays());
        System.out.println("4. Max Concurrent Reservations: " + settings.getMaxConcurrentReservations());
        System.out.println("Type 'back' to return.");
    }
}