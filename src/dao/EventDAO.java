package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.EventModel;

public class EventDAO {

    public boolean createEvent(EventModel event) {
        if (event == null) {
            return false;
        }

        String sql = "INSERT INTO events (organization_id, event_name, description, event_date, location, required_volunteers) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, event.getOrganizationId());
            ps.setString(2, event.getEventName());
            ps.setString(3, event.getDescription());
            ps.setDate(4, event.getEventDate());
            ps.setString(5, event.getLocation());
            ps.setInt(6, event.getRequiredVolunteers());

            int rowsInserted = ps.executeUpdate();
            return rowsInserted == 1;

        } catch (SQLException e) {
            System.out.println("Error creating event: " + e.getMessage());
            return false;
        }
    }

    public List<EventModel> getEventsByOrganization(int organizationId) {
        List<EventModel> events = new ArrayList<>();
        String sql = "SELECT event_id, organization_id, event_name, description, event_date, location, required_volunteers, status "
                + "FROM events WHERE organization_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, organizationId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(mapRowToEvent(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving events: " + e.getMessage());
        }

        return events;
    }

    public List<EventModel> getOpenEvents() {
        List<EventModel> events = new ArrayList<>();
        String sql = "SELECT event_id, organization_id, event_name, description, event_date, location, required_volunteers, status "
                + "FROM events WHERE status = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, "OPEN");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(mapRowToEvent(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving open events: " + e.getMessage());
        }

        return events;
    }

    private EventModel mapRowToEvent(ResultSet rs) throws SQLException {
        return new EventModel(
                rs.getInt("event_id"),
                rs.getInt("organization_id"),
                rs.getString("event_name"),
                rs.getString("description"),
                rs.getDate("event_date"),
                rs.getString("location"),
                rs.getInt("required_volunteers"),
                rs.getString("status"));
    }

    public boolean updateEvent(EventModel event) {
        if (event == null) {
            return false;
        }

        String sql = "UPDATE events SET event_name = ?, description = ?, event_date = ?, "
                + "location = ?, required_volunteers = ? WHERE event_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, event.getEventName());
            ps.setString(2, event.getDescription());
            ps.setDate(3, event.getEventDate());
            ps.setString(4, event.getLocation());
            ps.setInt(5, event.getRequiredVolunteers());
            ps.setInt(6, event.getEventId());

            int rowsUpdated = ps.executeUpdate();
            return rowsUpdated == 1;

        } catch (SQLException e) {
            System.out.println("Error updating event: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteEvent(int eventId) {
        String sql = "DELETE FROM events WHERE event_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, eventId);

            int rowsDeleted = ps.executeUpdate();
            return rowsDeleted == 1;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Cannot delete event because related records exist: " + e.getMessage());
            return false;
        } catch (SQLException e) {
            System.out.println("Error deleting event: " + e.getMessage());
            return false;
        }
    }

}
