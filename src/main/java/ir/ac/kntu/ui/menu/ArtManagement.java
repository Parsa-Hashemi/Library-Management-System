package ir.ac.kntu.ui.menu;

import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.ui.utils.ConsoleColors;

public class ArtManagement {
    private final String hello;

    public ArtManagement(String hello){
        this.hello=hello;
    }

    public void printManageUserMenu(User user) {
        System.out.println("\n--- Manage User: " + user.getFirstName() + " " + user.getLastName() + " ---");
        System.out.println(ConsoleColors.CYAN + "1." + ConsoleColors.RESET + " Toggle Status (Active/Inactive)");
        System.out.println(ConsoleColors.CYAN + "2." + ConsoleColors.RESET + " Reset Password");
        System.out.println(ConsoleColors.CYAN + "3." + ConsoleColors.RESET + " Edit Personal Info (Name/Surname)");
        System.out.println(ConsoleColors.CYAN + "4." + ConsoleColors.RESET + " Change ID");

        if (user instanceof RegularUser) {
            System.out.println(ConsoleColors.CYAN + "5." + ConsoleColors.RESET + " Change Contact Info (Email/Phone)");
        }

        int backOption = (user instanceof RegularUser) ? 6 : 5;
        System.out.println(ConsoleColors.CYAN + backOption + "." + ConsoleColors.RESET + " Back");
    }

    public String getHello() {
        return hello;
    }
}
