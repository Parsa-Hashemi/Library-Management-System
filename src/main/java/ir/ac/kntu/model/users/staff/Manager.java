package ir.ac.kntu.model.users.staff;

import ir.ac.kntu.api.Manageable;
import ir.ac.kntu.api.Storable;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.Validator;
import java.util.ArrayList;
import java.util.Set;

public class Manager extends User implements Manageable, Storable {
    private Manager parent;
    public Manager(String id, String firstName, String lastName, String password, Manager parent,boolean active) {
        super(id, firstName, lastName, password);
        this.parent = parent;
        this.setActive(active);
    }

    @Override
    public String toFileString() {
        String parentId = (parent != null) ? parent.getId() : "NONE";
        return getId() + "|" + getFirstName() + "|" + getLastName() + "|" +
                getPassword() + "|" + parentId + "|" + isActive();
    }

    @Override
    public void fromFileString(String data) {
        String[] parts = data.split("\\|");
        // parts[0] is ID, already used to create manager
        this.setFirstName(parts[1]);
        this.setLastName(parts[2]);
        this.setPassword(parts[3]);

        String parentId = parts[4];
        if (!parentId.equals("NONE")) {
            this.parent = (Manager) UserService.findManagerById(parentId);
        } else {
            this.parent = null;
        }
        this.setActive(Boolean.parseBoolean(parts[5]));
    }

    public double calculateTotalUnpaidPenalties() {
        double totalUnpaid = 0.0;
        ArrayList<RegularUser> allUsers = UserRepository.getInstance().getRegularUsers();

        for (RegularUser user : allUsers) {
            totalUnpaid += user.calculateTotalFine();
        }
        return totalUnpaid;
    }

    public boolean createAndAddSupporter(SupporterInfo supporterInfo) {
        if (!isValidSupporterInput(supporterInfo.id, supporterInfo.firstName, supporterInfo.lastName, supporterInfo.password)) {
            return false;
        }
        Supporter newSupporter = new Supporter(supporterInfo.id, supporterInfo.firstName, supporterInfo.lastName, supporterInfo.password);
        newSupporter.setManagedDepartments(supporterInfo.departments);
        UserRepository.getInstance().addSupporter(newSupporter);
        return true;
    }

    private boolean isValidSupporterInput(String id, String firstName, String lastName, String password) {
        if (id == null || id.isEmpty()) {
            ErrorHandler.printError(ErrorHandler.INVALID_INPUT);
            return false;
        }

        if (isDuplicateSupporterId(id)) {
            ErrorHandler.printError(ErrorHandler.DUPLICATE_USER_SUPPORTER);
            return false;
        }

        return validateSupporterDetails(firstName, lastName, password);
    }

    private boolean isDuplicateSupporterId(String id) {
        for (Supporter supporter : UserRepository.getInstance().getSupporters()) {
            if (supporter.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    private boolean validateSupporterDetails(String firstName, String lastName, String password) {
        if (!Validator.isValidName(firstName)) {
            ErrorHandler.printError(ErrorHandler.INVALID_FIRSTNAME);
            return false;
        }
        if (!Validator.isValidName(lastName)) {
            ErrorHandler.printError(ErrorHandler.INVALID_LASTNAME);
            return false;
        }
        if (!Validator.isValidPassword(password)) {
            ErrorHandler.printError(ErrorHandler.INVALID_PASSWORD);
            return false;
        }
        return true;
    }

    public void assignDepartmentToSupporter(Supporter supporter, Set<Department> departments) {
        if (supporter != null && departments != null) {
            supporter.setManagedDepartments(departments);
        }
    }

    @Override
    public Manager getParent() {
        return parent;
    }

    @Override
    public String getUserRole() {
        return "Manager";
    }

    public static class SupporterInfo {
        private final String id, firstName, lastName, password;
        private final Set<Department> departments;

        public SupporterInfo(String id, String firstName, String lastName, String password, Set<Department> departments) {
            this.id = id;
            this.firstName = firstName;
            this.lastName = lastName;
            this.password = password;
            this.departments = departments;
        }
    }
}