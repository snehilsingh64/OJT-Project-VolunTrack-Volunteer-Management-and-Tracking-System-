import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import database.DBConnection;
import model.UserModel;
import service.UserService;

public class UserRegistrationTest {

    public static void main(String[] args) {
        String uniqueEmail = "testuser_" + System.currentTimeMillis() + "@example.com";
        String testPassword = "TestPass123!";
        UserModel testUser = new UserModel(0, "Test Volunteer", uniqueEmail, testPassword, "volunteer");

        UserService userService = new UserService();

        // 1. Register user via UserService
        boolean registered = userService.registerUser(testUser);
        if (registered) {
            System.out.println("[PASS] User registration succeeded for: " + uniqueEmail);
        } else {
            System.out.println("[FAIL] User registration failed for: " + uniqueEmail);
            return;
        }

        // Verify insertion in MySQL users table
        String verifySql = "SELECT name, email, role FROM users WHERE email = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(verifySql)) {

            ps.setString(1, uniqueEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("[PASS] Database verification succeeded:");
                    System.out.println("  Name: " + rs.getString("name"));
                    System.out.println("  Email: " + rs.getString("email"));
                    System.out.println("  Role: " + rs.getString("role"));
                } else {
                    System.out.println("[FAIL] Database verification failed: user not found in users table.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database verification error: " + e.getMessage());
        }

        // 2. Login with correct email and password (expect success)
        UserModel loggedInUser = userService.loginUser(uniqueEmail, testPassword);
        if (loggedInUser != null) {
            System.out.println("[PASS] Login succeeded for: " + loggedInUser.getEmail()
                    + " (ID: " + loggedInUser.getUserId() + ", Role: " + loggedInUser.getRole() + ")");
        } else {
            System.out.println("[FAIL] Login failed for valid credentials.");
        }

        // 3. Login with wrong password (expect failure)
        UserModel wrongPasswordResult = userService.loginUser(uniqueEmail, "WrongPassword!");
        if (wrongPasswordResult == null) {
            System.out.println("[PASS] Login rejected wrong password.");
        } else {
            System.out.println("[FAIL] Login unexpectedly succeeded with wrong password.");
        }

        // 4. Login with unregistered email (expect failure)
        String unregisteredEmail = "unregistered_" + System.currentTimeMillis() + "@example.com";
        UserModel unregisteredResult = userService.loginUser(unregisteredEmail, testPassword);
        if (unregisteredResult == null) {
            System.out.println("[PASS] Login rejected unregistered email.");
        } else {
            System.out.println("[FAIL] Login unexpectedly succeeded for unregistered email.");
        }

        // 5. Login with null and empty inputs (expect safe failure)
        boolean nullEmailRejected = userService.loginUser(null, testPassword) == null;
        boolean nullPasswordRejected = userService.loginUser(uniqueEmail, null) == null;
        boolean emptyEmailRejected = userService.loginUser("", testPassword) == null;
        boolean blankEmailRejected = userService.loginUser("   ", testPassword) == null;
        boolean emptyPasswordRejected = userService.loginUser(uniqueEmail, "") == null;

        if (nullEmailRejected && nullPasswordRejected && emptyEmailRejected
                && blankEmailRejected && emptyPasswordRejected) {
            System.out.println("[PASS] Login safely rejected all null/empty/blank inputs.");
        } else {
            System.out.println("[FAIL] Login did not reject all null/empty/blank inputs.");
        }
    }
}
