package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.OrganizationModel;

public class OrganizationDAO {

    public boolean registerOrganization(OrganizationModel organization) {
        if (organization == null) {
            return false;
        }

        String sql = "INSERT INTO organizations (user_id, organization_name, contact_number, address) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, organization.getUserId());
            ps.setString(2, organization.getOrganizationName());
            ps.setString(3, organization.getContactNumber());
            ps.setString(4, organization.getAddress());

            int rowsInserted = ps.executeUpdate();
            return rowsInserted == 1;

        } catch (SQLException e) {
            System.out.println("Error registering organization: " + e.getMessage());
            return false;
        }
    }

    public OrganizationModel getOrganizationByUserId(int userId) {
        String sql = "SELECT organization_id, user_id, organization_name, contact_number, address, verification_status "
                + "FROM organizations WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToOrganization(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving organization: " + e.getMessage());
        }

        return null;
    }

    public List<OrganizationModel> getPendingOrganizations() {
        List<OrganizationModel> pendingOrganizations = new ArrayList<>();
        String sql = "SELECT organization_id, user_id, organization_name, contact_number, address, verification_status "
                + "FROM organizations WHERE verification_status = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, "PENDING");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pendingOrganizations.add(mapRowToOrganization(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving pending organizations: " + e.getMessage());
        }

        return pendingOrganizations;
    }

    public boolean updateVerificationStatus(int organizationId, String status) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            return false;
        }

        String sql = "UPDATE organizations SET verification_status = ? WHERE organization_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, organizationId);

            int rowsUpdated = ps.executeUpdate();
            return rowsUpdated == 1;

        } catch (SQLException e) {
            System.out.println("Error updating verification status: " + e.getMessage());
            return false;
        }
    }

    private OrganizationModel mapRowToOrganization(ResultSet rs) throws SQLException {
        return new OrganizationModel(
                rs.getInt("organization_id"),
                rs.getInt("user_id"),
                rs.getString("organization_name"),
                rs.getString("contact_number"),
                rs.getString("address"),
                rs.getString("verification_status"));
    }

}
