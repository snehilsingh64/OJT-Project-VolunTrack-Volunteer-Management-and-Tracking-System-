import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import database.DBConnection;
import service.OrganizationService;

public class OrganizationRegistrationTest {

    public static void main(String[] args) {
        OrganizationService organizationService = new OrganizationService();

        long timestamp = System.currentTimeMillis();
        String uniqueEmail = "org_" + timestamp + "@example.com";
        String testPassword = "OrgPass123!";

        // 1. Successful organization registration
        boolean registered = organizationService.registerOrganization(
                "Org Admin",
                uniqueEmail,
                testPassword,
                "Helping Hands Foundation",
                "9876543210",
                "123 Community Road");

        if (registered) {
            System.out.println("[PASS] Organization registration succeeded for: " + uniqueEmail);
        } else {
            System.out.println("[FAIL] Organization registration failed for: " + uniqueEmail);
            return;
        }

        // 2-6. Database verification via SELECT queries
        int userIdFromUsers = -1;
        String userSql = "SELECT user_id, name, email, role FROM users WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(userSql)) {

            ps.setString(1, uniqueEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    userIdFromUsers = rs.getInt("user_id");
                    String role = rs.getString("role");
                    System.out.println("[PASS] User record found in users table (user_id: " + userIdFromUsers + ").");

                    if ("ORGANIZATION".equals(role)) {
                        System.out.println("[PASS] User role is ORGANIZATION.");
                    } else {
                        System.out.println("[FAIL] Expected role ORGANIZATION, found: " + role);
                    }
                } else {
                    System.out.println("[FAIL] User record not found in users table.");
                    return;
                }
            }

            String orgSql = "SELECT organization_id, user_id, organization_name, contact_number, address, verification_status "
                    + "FROM organizations WHERE user_id = ?";

            try (PreparedStatement orgPs = connection.prepareStatement(orgSql)) {
                orgPs.setInt(1, userIdFromUsers);
                try (ResultSet orgRs = orgPs.executeQuery()) {
                    if (orgRs.next()) {
                        int orgId = orgRs.getInt("organization_id");
                        int userIdFromOrgs = orgRs.getInt("user_id");
                        String orgName = orgRs.getString("organization_name");
                        String status = orgRs.getString("verification_status");

                        System.out.println("[PASS] Organization record found in organizations table (organization_id: "
                                + orgId + ", name: " + orgName + ").");

                        if (userIdFromOrgs == userIdFromUsers) {
                            System.out.println("[PASS] Both records share the same user_id: " + userIdFromUsers);
                        } else {
                            System.out.println("[FAIL] user_id mismatch: users=" + userIdFromUsers
                                    + ", organizations=" + userIdFromOrgs);
                        }

                        if ("PENDING".equals(status)) {
                            System.out.println("[PASS] verification_status is PENDING.");
                        } else {
                            System.out.println("[FAIL] Expected verification_status PENDING, found: " + status);
                        }
                    } else {
                        System.out.println("[FAIL] Organization record not found in organizations table.");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("[FAIL] Database verification error: " + e.getMessage());
        }

        // 7. Duplicate email registration should fail
        boolean duplicateResult = organizationService.registerOrganization(
                "Duplicate Admin",
                uniqueEmail,
                testPassword,
                "Another Organization",
                "9998887776",
                "456 Main Street");

        if (!duplicateResult) {
            System.out.println("[PASS] Duplicate email registration failed as expected.");
        } else {
            System.out.println("[FAIL] Duplicate email registration unexpectedly succeeded.");
        }

        // 8. Invalid required inputs (null and blank values) should fail safely
        String invalidTestEmail = "org_invalid_" + timestamp + "@example.com";
        boolean nullNameRejected = !organizationService.registerOrganization(
                null, invalidTestEmail, testPassword, "Valid Org", "1234567890", "Address");
        boolean blankNameRejected = !organizationService.registerOrganization(
                "   ", invalidTestEmail, testPassword, "Valid Org", "1234567890", "Address");
        boolean nullEmailRejected = !organizationService.registerOrganization(
                "Valid Name", null, testPassword, "Valid Org", "1234567890", "Address");
        boolean blankEmailRejected = !organizationService.registerOrganization(
                "Valid Name", "   ", testPassword, "Valid Org", "1234567890", "Address");
        boolean nullPasswordRejected = !organizationService.registerOrganization(
                "Valid Name", invalidTestEmail, null, "Valid Org", "1234567890", "Address");
        boolean emptyPasswordRejected = !organizationService.registerOrganization(
                "Valid Name", invalidTestEmail, "", "Valid Org", "1234567890", "Address");
        boolean nullOrgNameRejected = !organizationService.registerOrganization(
                "Valid Name", invalidTestEmail, testPassword, null, "1234567890", "Address");
        boolean blankOrgNameRejected = !organizationService.registerOrganization(
                "Valid Name", invalidTestEmail, testPassword, "   ", "1234567890", "Address");

        if (nullNameRejected && blankNameRejected && nullEmailRejected && blankEmailRejected
                && nullPasswordRejected && emptyPasswordRejected
                && nullOrgNameRejected && blankOrgNameRejected) {
            System.out.println("[PASS] All null and blank required inputs were safely rejected.");
        } else {
            System.out.println("[FAIL] One or more null/blank required inputs were not rejected.");
        }

        // 9. Optional contact number and address as null or empty
        String nullOptionalEmail = "org_null_opt_" + timestamp + "@example.com";
        boolean nullOptionalResult = organizationService.registerOrganization(
                "Org Admin Null Opt",
                nullOptionalEmail,
                testPassword,
                "Minimal Info Org",
                null,
                null);

        if (nullOptionalResult) {
            System.out.println("[PASS] Registration succeeded with null contactNumber and address.");
        } else {
            System.out.println("[FAIL] Registration failed with null contactNumber and address.");
        }

        String emptyOptionalEmail = "org_empty_opt_" + timestamp + "@example.com";
        boolean emptyOptionalResult = organizationService.registerOrganization(
                "Org Admin Empty Opt",
                emptyOptionalEmail,
                testPassword,
                "Minimal Info Org 2",
                "",
                "");

        if (emptyOptionalResult) {
            System.out.println("[PASS] Registration succeeded with empty contactNumber and address.");
        } else {
            System.out.println("[FAIL] Registration failed with empty contactNumber and address.");
        }
    }
}
