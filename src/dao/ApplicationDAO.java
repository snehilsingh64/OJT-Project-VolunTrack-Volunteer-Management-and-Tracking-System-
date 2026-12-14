package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.ApplicationModel;

public class ApplicationDAO {

    public boolean applyForEvent(ApplicationModel application) {
        if (application == null) {
            return false;
        }

        String sql = "INSERT INTO applications (event_id, volunteer_id) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, application.getEventId());
            ps.setInt(2, application.getVolunteerId());

            int rowsInserted = ps.executeUpdate();
            return rowsInserted == 1;

        } catch (SQLException e) {
            System.out.println("Error submitting application: " + e.getMessage());
            return false;
        }
    }

    public List<ApplicationModel> getApplicationsByVolunteer(int volunteerId) {
        List<ApplicationModel> applications = new ArrayList<>();
        String sql = "SELECT application_id, event_id, volunteer_id, application_date, status "
                + "FROM applications WHERE volunteer_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, volunteerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapRowToApplication(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving volunteer applications: " + e.getMessage());
        }

        return applications;
    }

    public List<ApplicationModel> getApplicationsByEvent(int eventId) {
        List<ApplicationModel> applications = new ArrayList<>();
        String sql = "SELECT application_id, event_id, volunteer_id, application_date, status "
                + "FROM applications WHERE event_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, eventId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapRowToApplication(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving event applications: " + e.getMessage());
        }

        return applications;
    }

    public boolean updateApplicationStatus(int applicationId, String status) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            return false;
        }

        String sql = "UPDATE applications SET status = ? WHERE application_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);

            int rowsUpdated = ps.executeUpdate();
            return rowsUpdated == 1;

        } catch (SQLException e) {
            System.out.println("Error updating application status: " + e.getMessage());
            return false;
        }
    }

    private ApplicationModel mapRowToApplication(ResultSet rs) throws SQLException {
        return new ApplicationModel(
                rs.getInt("application_id"),
                rs.getInt("event_id"),
                rs.getInt("volunteer_id"),
                rs.getTimestamp("application_date"),
                rs.getString("status"));
    }

}
