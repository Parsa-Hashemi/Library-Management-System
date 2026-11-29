package ir.ac.kntu.service.auth;

import ir.ac.kntu.exception.AuthenticationException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.email.Email;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.ui.utils.UIArt;
import ir.ac.kntu.ui.utils.Validator;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class AuthHandler {
    private final Scanner scanner;
    private final Random random = new Random();
    private static final String STR_BACK = "back";
    private static final String CANCELLED="Cancelled";

    public AuthHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void signUpFlow() {
        try {
            UIArt.printSignUp();
            UIArt.printAccountTypeMenu();
            String typeChoice = prompt("Select account type (1-3): ");
            int choice = Integer.parseInt(typeChoice);

            if (choice < 1 || choice > 3) {
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
            }
            processRegistrationForm(choice);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid format! Please enter a number.");
        } catch (InvalidInputException e) {
            if (!CANCELLED.equalsIgnoreCase(e.getMessage())) {
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private void processRegistrationForm(int choiceFinal) {

        String firstName = getRegisterFirstName();
        String lastName = getRegisterLastName();
        String email = getRegisterEmail();
        String phone = getRegisterPhone();
        String password = getRegisterPassword();

        UserRegistrationData data = new UserRegistrationData(0, null, "",
                firstName, lastName, password, email, phone, null);

        finalizeUserRegistration(data, choiceFinal);
    }

    private String getRegisterFirstName() {
        String name = prompt("Enter your First Name: ");
        if (!Validator.isValidName(name)) {
            throw new InvalidInputException(ErrorHandler.INVALID_FIRSTNAME);
        }
        return name;
    }

    private String getRegisterLastName() {
        String name = prompt("Enter your Last Name: ");
        if (!Validator.isValidName(name)) {
            throw new InvalidInputException(ErrorHandler.INVALID_LASTNAME);
        }
        return name;
    }

    private String getRegisterEmail() {
        String email = prompt("Enter your Email: ");
        if (!Validator.isValidEmail(email)) {
            throw new InvalidInputException(ErrorHandler.INVALID_EMAIL);
        }

        return email;    }

    private String getRegisterPhone() {
        String phone = prompt("Enter your Phone Number: ");
        if (!Validator.isValidPhone(phone)) {
            throw new InvalidInputException(ErrorHandler.INVALID_PHONE);
        }

        return phone;
    }

    private String getRegisterPassword() {
        String password = prompt("Create a Password: ");
        if (!Validator.isValidPassword(password)) {
            throw new InvalidInputException(ErrorHandler.INVALID_PASSWORD);
        }

        return password;
    }

    private void finalizeUserRegistration(UserRegistrationData data, int choice) {
        RegularUser newUser = UserService.signUpRegularUser(data, choice);
        if (newUser == null) {
            throw new InvalidInputException(ErrorHandler.DUPLICATE_USER);
        }
        UserRepository.getInstance().addRegularUser(newUser);
        System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Account created successfully!" + ConsoleColors.RESET);
        System.out.println("Your ID is: " + ConsoleColors.YELLOW + newUser.getId() + ConsoleColors.RESET);
        System.out.println("================================================");
    }

    public RegularUser loginFlow() {
        try {
            System.out.print(UIArt.LOGIN_BANNER);
            String id = prompt("Enter your Email or Phone Number: ");
            String pass = prompt("Enter your Password: ");

            if (Validator.isValidEmail(id)) {
                return handleEmailLogin(id, pass);
            } else if (Validator.isValidPhone(id)) {
                return handlePhoneLogin(id, pass);
            } else {
                throw new InvalidInputException(id.contains("@") ? ErrorHandler.INVALID_EMAIL : ErrorHandler.INVALID_PHONE);
            }
        } catch (InvalidInputException | AuthenticationException e) {
            if (!CANCELLED.equalsIgnoreCase(e.getMessage())) {
                ErrorHandler.printError(e.getMessage());
            }
            return null;
        }
    }

    private RegularUser handleEmailLogin(String email, String password) {
        System.out.println(ConsoleColors.GREEN + "\n[System] Logging in via EMAIL: " +
                ConsoleColors.YELLOW + email + ConsoleColors.RESET);
        Object loggedInObjUser = UserService.loginRegularUserWithEmail(email, password);
        if (loggedInObjUser == null) {
            if(blackListed(email,true)){
                throw new AuthenticationException(ErrorHandler.MEMBER_DELETED);
            }else {
                throw new AuthenticationException(ErrorHandler.MEMBER_NOT_FOUND);
            }
        }
        RegularUser user = (RegularUser) loggedInObjUser;
        if (!authenticateWithEmailRegular(user)) {
            throw new AuthenticationException("Authentication failed: Incorrect verification code.");
        }

        return user;
    }

    private RegularUser handlePhoneLogin(String phone, String password) {
        System.out.println(ConsoleColors.GREEN + "\n[System] Logging in via PHONE: " +
                ConsoleColors.YELLOW + phone + ConsoleColors.RESET);
        Object loggedInObjUser = UserService.loginRegularUserWithPhone(phone, password);
        if (loggedInObjUser == null) {
            if(blackListed(phone,false)) {
                throw new AuthenticationException(ErrorHandler.MEMBER_DELETED);
            } else {
                throw new AuthenticationException(ErrorHandler.MEMBER_NOT_FOUND);
            }
        }
        return (RegularUser) loggedInObjUser;
    }

    public boolean blackListed(String phoneOrEmail,boolean email){
        ArrayList<User> source=new ArrayList<>(UserRepository.getInstance().getBlacklistedUsers());
        for(User user:source){
            if(user instanceof RegularUser ){
                if(!email && ((RegularUser) user).getPhoneNumber().equals(phoneOrEmail)){
                    return true;
                }else if(email && ((RegularUser) user).getEmail().equals(phoneOrEmail)){
                    return true;
                }
            }else{
                if(user.getUsername().equals(phoneOrEmail)){
                    return true;
                }
            }
        }
        return false;
    }

    public boolean authenticateWithEmailRegular(RegularUser reg) {
        int code = random.nextInt(100, 501);
        Email.sendVerificationCode(reg.getEmail(), Integer.toString(code));
        String input = prompt(" Please Enter the Verification Code: ");
        if (!Validator.isNumeric(input) || Integer.parseInt(input) != code) {
            throw new AuthenticationException(" The verification code is incorrect!");
        }

        return true;
    }

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        return input;
    }
}
