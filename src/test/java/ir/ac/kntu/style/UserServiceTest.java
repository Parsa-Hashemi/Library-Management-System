//package ir.ac.kntu.style;
//import ir.ac.kntu.model.users.regular.RegularUser;
//import ir.ac.kntu.repository.UserRepository;
//import ir.ac.kntu.service.auth.UserRegistrationData;
//import ir.ac.kntu.service.system.UserService;
//import org.junit.jupiter.api.Test;
//import static org.junit.jupiter.api.Assertions.*;
//
//public class UserServiceTest {
//    @Test
//    void testSignUpAndLoginRegularUser() {
//        UserRegistrationData userRegistrationData=new UserRegistrationData(0,null,"","Ali", "Alavi","Pass123!","ali@test.com","09120000000",null);
//        RegularUser user = UserService.signUpRegularUser(userRegistrationData, 1);
//        assertNotNull(user);
//        UserRepository.getInstance().addRegularUser(user);
//
//        RegularUser loggedInUser = UserService.loginRegularUserWithPhone("09120000000", "Pass123!");
//        assertNotNull(loggedInUser);
//        assertEquals("Ali", loggedInUser.getFirstName());
//
//        RegularUser failedLogin = UserService.loginRegularUserWithEmail("ali@test.com", "WrongPass");
//        assertNull(failedLogin);
//    }
//
//    @Test
//    void testFindSeller() {
//        assertNull(UserService.findSellerByName("NonExistentStore"));
//    }
//}
