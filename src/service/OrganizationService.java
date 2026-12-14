package service;

import java.util.List;

import dao.OrganizationDAO;
import dao.UserDAO;
import model.OrganizationModel;
import model.UserModel;

public class OrganizationService {

    private static final String ROLE_ORGANIZATION = "ORGANIZATION";

    private final UserService userService;
    private final UserDAO userDAO;
    private final OrganizationDAO organizationDAO;

    public OrganizationService() {
        this.userService = new UserService();
        this.userDAO = new UserDAO();
        this.organizationDAO = new OrganizationDAO();
    }

    /**
     * Registers a new organization account:
     * 1. Validates required inputs.
     * 2. Registers the user with role "ORGANIZATION" via UserService (hashing the password).
     * 3. Fetches the generated user_id using UserDAO.getUserByEmail().
     * 4. Inserts the organization record via OrganizationDAO with MySQL default status PENDING.
     */
    public boolean registerOrganization(String name, String email, String password,
            String organizationName, String contactNumber, String address) {

        if (isNullOrEmpty(name) || isNullOrEmpty(email)
                || password == null || password.isEmpty()
                || isNullOrEmpty(organizationName)) {
            return false;
        }

        String trimmedName = name.trim();
        String trimmedEmail = email.trim();
        String trimmedOrgName = organizationName.trim();
        String cleanContact = (contactNumber != null) ? contactNumber.trim() : null;
        String cleanAddress = (address != null) ? address.trim() : null;

        // Step 1: Create UserModel with role "ORGANIZATION"
        UserModel user = new UserModel(0, trimmedName, trimmedEmail, password, ROLE_ORGANIZATION);

        // Step 2: Register user via UserService so password hashing is applied
        boolean userRegistered = userService.registerUser(user);
        if (!userRegistered) {
            return false;
        }

        // Step 3: Retrieve the newly created user to obtain the auto-generated user_id
        UserModel registeredUser = userDAO.getUserByEmail(trimmedEmail);
        if (registeredUser == null) {
            return false;
        }

        int generatedUserId = registeredUser.getUserId();

        // Step 4: Create OrganizationModel linked to generatedUserId (status defaults to PENDING in MySQL)
        OrganizationModel organization = new OrganizationModel(
                0,
                generatedUserId,
                trimmedOrgName,
                cleanContact,
                cleanAddress,
                null);

        // Step 5: Register organization in database
        return organizationDAO.registerOrganization(organization);
    }

    /**
     * Retrieves the organization profile linked to the given user ID,
     * or returns null if the user ID is invalid or not found.
     */
    public OrganizationModel getOrganizationByUserId(int userId) {
        if (userId <= 0) {
            return null;
        }
        return organizationDAO.getOrganizationByUserId(userId);
    }

    /**
     * Retrieves all organizations with PENDING verification status.
     */
    public List<OrganizationModel> getPendingOrganizations() {
        return organizationDAO.getPendingOrganizations();
    }

    /**
     * Approves an organization by updating its verification status to APPROVED.
     */
    public boolean approveOrganization(int organizationId) {
        if (organizationId <= 0) {
            return false;
        }
        return organizationDAO.updateVerificationStatus(organizationId, "APPROVED");
    }

    /**
     * Rejects an organization by updating its verification status to REJECTED.
     */
    public boolean rejectOrganization(int organizationId) {
        if (organizationId <= 0) {
            return false;
        }
        return organizationDAO.updateVerificationStatus(organizationId, "REJECTED");
    }

    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

}
