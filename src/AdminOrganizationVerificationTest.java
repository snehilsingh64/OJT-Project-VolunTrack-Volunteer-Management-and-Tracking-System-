import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import database.DBConnection;
import model.OrganizationModel;
import service.OrganizationService;

public class AdminOrganizationVerificationTest {

    public static void main(String[] args) {
        OrganizationService organizationService = new OrganizationService();
        long timestamp = System.currentTimeMillis();

        // 1. Retrieve current pending organizations and display IDs and names
        List<OrganizationModel> initialPending = organizationService.getPendingOrganizations();
        System.out.println("[PASS] Retrieved " + initialPending.size() + " pending organization(s):");
        for (OrganizationModel org : initialPending) {
            System.out.println("  - ID: " + org.getOrganizationId() + ", Name: " + org.getOrganizationName());
        }

        // 2. Register a uniquely named test organization for approval
        String approveOrgName = "ApproveTestOrg_" + timestamp;
        String approveEmail = "approve_org_" + timestamp + "@example.com";
        boolean registeredForApprove = organizationService.registerOrganization(
                "Approve Admin",
                approveEmail,
                "TestPass123!",
                approveOrgName,
                "9876500001",
                "101 Green Avenue");

        if (registeredForApprove) {
            System.out.println("[PASS] Registered test organization for approval: " + approveOrgName);
        } else {
            System.out.println("[FAIL] Failed to register test organization for approval.");
            return;
        }

        // 3. Confirm the newly registered organization appears in pending list with PENDING status
        List<OrganizationModel> pendingAfterFirst = organizationService.getPendingOrganizations();
        OrganizationModel approveOrg = findByName(pendingAfterFirst, approveOrgName);
        if (approveOrg != null && "PENDING".equals(approveOrg.getVerificationStatus())) {
            System.out.println("[PASS] Newly registered organization found in pending list (ID: "
                    + approveOrg.getOrganizationId() + ", Status: " + approveOrg.getVerificationStatus() + ").");
        } else {
            System.out.println("[FAIL] Newly registered organization not found in pending list with PENDING status.");
            return;
        }

        int approveOrgId = approveOrg.getOrganizationId();

        // 4. Approve the organization and verify database status is APPROVED
        boolean approved = organizationService.approveOrganization(approveOrgId);
        String approveDbStatus = getVerificationStatusFromDb(approveOrgId);
        if (approved && "APPROVED".equals(approveDbStatus)) {
            System.out.println("[PASS] Organization ID " + approveOrgId + " approved; DB status is APPROVED.");
        } else {
            System.out.println("[FAIL] Organization approval failed (method=" + approved
                    + ", dbStatus=" + approveDbStatus + ").");
        }

        // 5. Confirm approved organization no longer appears in pending list
        List<OrganizationModel> pendingAfterApprove = organizationService.getPendingOrganizations();
        if (!containsOrganizationId(pendingAfterApprove, approveOrgId)) {
            System.out.println("[PASS] Approved organization ID " + approveOrgId + " is no longer in pending list.");
        } else {
            System.out.println("[FAIL] Approved organization ID " + approveOrgId + " still appears in pending list.");
        }

        // 6. Register another uniquely named test organization for rejection
        String rejectOrgName = "RejectTestOrg_" + timestamp;
        String rejectEmail = "reject_org_" + timestamp + "@example.com";
        boolean registeredForReject = organizationService.registerOrganization(
                "Reject Admin",
                rejectEmail,
                "TestPass123!",
                rejectOrgName,
                "9876500002",
                "202 Blue Street");

        if (registeredForReject) {
            System.out.println("[PASS] Registered test organization for rejection: " + rejectOrgName);
        } else {
            System.out.println("[FAIL] Failed to register test organization for rejection.");
            return;
        }

        List<OrganizationModel> pendingAfterSecond = organizationService.getPendingOrganizations();
        OrganizationModel rejectOrg = findByName(pendingAfterSecond, rejectOrgName);
        if (rejectOrg == null) {
            System.out.println("[FAIL] Second test organization not found in pending list.");
            return;
        }

        int rejectOrgId = rejectOrg.getOrganizationId();

        // 7. Reject the organization and verify database status is REJECTED
        boolean rejected = organizationService.rejectOrganization(rejectOrgId);
        String rejectDbStatus = getVerificationStatusFromDb(rejectOrgId);
        if (rejected && "REJECTED".equals(rejectDbStatus)) {
            System.out.println("[PASS] Organization ID " + rejectOrgId + " rejected; DB status is REJECTED.");
        } else {
            System.out.println("[FAIL] Organization rejection failed (method=" + rejected
                    + ", dbStatus=" + rejectDbStatus + ").");
        }

        // 8. Confirm rejected organization no longer appears in pending list
        List<OrganizationModel> pendingAfterReject = organizationService.getPendingOrganizations();
        if (!containsOrganizationId(pendingAfterReject, rejectOrgId)) {
            System.out.println("[PASS] Rejected organization ID " + rejectOrgId + " is no longer in pending list.");
        } else {
            System.out.println("[FAIL] Rejected organization ID " + rejectOrgId + " still appears in pending list.");
        }

        // 9. Verify invalid organization IDs (zero and negative) are rejected
        boolean zeroRejected = !organizationService.approveOrganization(0)
                && !organizationService.rejectOrganization(0);
        boolean negativeRejected = !organizationService.approveOrganization(-5)
                && !organizationService.rejectOrganization(-5);

        if (zeroRejected && negativeRejected) {
            System.out.println("[PASS] Zero and negative organization IDs were safely rejected.");
        } else {
            System.out.println("[FAIL] Zero or negative organization ID was not rejected.");
        }

        // 10. Verify unknown positive organization ID does not report a successful update
        int unknownOrgId = 999999999;
        boolean unknownApproveFailed = !organizationService.approveOrganization(unknownOrgId);
        boolean unknownRejectFailed = !organizationService.rejectOrganization(unknownOrgId);

        if (unknownApproveFailed && unknownRejectFailed) {
            System.out.println("[PASS] Unknown positive organization ID (" + unknownOrgId + ") did not report success.");
        } else {
            System.out.println("[FAIL] Unknown positive organization ID (" + unknownOrgId + ") unexpectedly succeeded.");
        }
    }

    private static OrganizationModel findByName(List<OrganizationModel> organizations, String orgName) {
        for (OrganizationModel org : organizations) {
            if (orgName.equals(org.getOrganizationName())) {
                return org;
            }
        }
        return null;
    }

    private static boolean containsOrganizationId(List<OrganizationModel> organizations, int organizationId) {
        for (OrganizationModel org : organizations) {
            if (org.getOrganizationId() == organizationId) {
                return true;
            }
        }
        return false;
    }

    private static String getVerificationStatusFromDb(int organizationId) {
        String sql = "SELECT verification_status FROM organizations WHERE organization_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, organizationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("verification_status");
                }
            }
        } catch (SQLException e) {
            System.out.println("[FAIL] Database verification error: " + e.getMessage());
        }

        return null;
    }
}
