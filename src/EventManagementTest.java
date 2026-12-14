import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import database.DBConnection;
import model.EventModel;
import service.EventService;
import service.OrganizationService;

public class EventManagementTest {

    public static void main(String[] args) {
        OrganizationService organizationService = new OrganizationService();
        EventService eventService = new EventService();
        long timestamp = System.currentTimeMillis();

        // 1. Register a uniquely named test organization
        String orgName = "EventTestOrg_" + timestamp;
        String orgEmail = "event_org_" + timestamp + "@example.com";
        boolean orgRegistered = organizationService.registerOrganization(
                "Event Org Admin",
                orgEmail,
                "TestPass123!",
                orgName,
                "9876512345",
                "500 Event Plaza");

        if (orgRegistered) {
            System.out.println("[PASS] Registered test organization: " + orgName);
        } else {
            System.out.println("[FAIL] Failed to register test organization.");
            return;
        }

        // 2. Retrieve generated organization_id from MySQL using SELECT and PreparedStatement
        int organizationId = getOrganizationIdByName(orgName);
        if (organizationId > 0) {
            System.out.println("[PASS] Retrieved organization_id from database: " + organizationId);
        } else {
            System.out.println("[FAIL] Could not retrieve organization_id for: " + orgName);
            return;
        }

        // 3. Create an event for that organization using EventService.createEvent()
        String eventName = "Beach Cleanup Drive " + timestamp;
        String description = "Community coastal cleanup";
        Date eventDate = Date.valueOf("2026-12-25");
        String location = "City Beach";
        int requiredVolunteers = 15;

        EventModel newEvent = new EventModel(
                0,
                organizationId,
                eventName,
                description,
                eventDate,
                location,
                requiredVolunteers,
                null);

        boolean eventCreated = eventService.createEvent(newEvent);
        if (eventCreated) {
            System.out.println("[PASS] Event created via EventService: " + eventName);
        } else {
            System.out.println("[FAIL] Failed to create event via EventService.");
            return;
        }

        // 4 & 5. Verify event in MySQL with correct organization_id, details, and default status OPEN
        verifyEventInDatabase(organizationId, eventName, description, eventDate, location, requiredVolunteers);

        // 6. Retrieve events using getEventsByOrganization() and confirm the created event appears
        List<EventModel> orgEvents = eventService.getEventsByOrganization(organizationId);
        boolean foundInService = false;
        for (EventModel event : orgEvents) {
            if (eventName.equals(event.getEventName())
                    && event.getOrganizationId() == organizationId
                    && "OPEN".equals(event.getStatus())) {
                foundInService = true;
                System.out.println("[PASS] Event retrieved via getEventsByOrganization() (event_id: "
                        + event.getEventId() + ", status: " + event.getStatus() + ").");
                break;
            }
        }
        if (!foundInService) {
            System.out.println("[FAIL] Created event was not found via getEventsByOrganization().");
        }

        // 7. Verify invalid event data is rejected
        boolean nullEventRejected = !eventService.createEvent(null);
        boolean zeroOrgIdRejected = !eventService.createEvent(
                new EventModel(0, 0, eventName, description, eventDate, location, requiredVolunteers, null));
        boolean negativeOrgIdRejected = !eventService.createEvent(
                new EventModel(0, -1, eventName, description, eventDate, location, requiredVolunteers, null));
        boolean emptyNameRejected = !eventService.createEvent(
                new EventModel(0, organizationId, "", description, eventDate, location, requiredVolunteers, null));
        boolean blankNameRejected = !eventService.createEvent(
                new EventModel(0, organizationId, "   ", description, eventDate, location, requiredVolunteers, null));
        boolean nullDateRejected = !eventService.createEvent(
                new EventModel(0, organizationId, eventName, description, null, location, requiredVolunteers, null));
        boolean zeroVolunteersRejected = !eventService.createEvent(
                new EventModel(0, organizationId, eventName, description, eventDate, location, 0, null));
        boolean negativeVolunteersRejected = !eventService.createEvent(
                new EventModel(0, organizationId, eventName, description, eventDate, location, -5, null));

        if (nullEventRejected && zeroOrgIdRejected && negativeOrgIdRejected
                && emptyNameRejected && blankNameRejected && nullDateRejected
                && zeroVolunteersRejected && negativeVolunteersRejected) {
            System.out.println("[PASS] All invalid event inputs were safely rejected.");
        } else {
            System.out.println("[FAIL] One or more invalid event inputs were not rejected.");
        }

        // 8. Verify invalid organization IDs return an empty event list
        List<EventModel> zeroOrgEvents = eventService.getEventsByOrganization(0);
        List<EventModel> negativeOrgEvents = eventService.getEventsByOrganization(-10);

        if (zeroOrgEvents.isEmpty() && negativeOrgEvents.isEmpty()) {
            System.out.println("[PASS] Invalid organization IDs returned empty event lists.");
        } else {
            System.out.println("[FAIL] Invalid organization IDs did not return empty event lists.");
        }
    }

    private static int getOrganizationIdByName(String organizationName) {
        String sql = "SELECT organization_id FROM organizations WHERE organization_name = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, organizationName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("organization_id");
                }
            }
        } catch (SQLException e) {
            System.out.println("[FAIL] Database error retrieving organization_id: " + e.getMessage());
        }

        return -1;
    }

    private static void verifyEventInDatabase(int organizationId, String expectedName,
            String expectedDescription, Date expectedDate, String expectedLocation, int expectedVolunteers) {

        String sql = "SELECT event_id, organization_id, event_name, description, event_date, "
                + "location, required_volunteers, status FROM events "
                + "WHERE organization_id = ? AND event_name = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, organizationId);
            ps.setString(2, expectedName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int dbOrgId = rs.getInt("organization_id");
                    String dbDescription = rs.getString("description");
                    Date dbDate = rs.getDate("event_date");
                    String dbLocation = rs.getString("location");
                    int dbVolunteers = rs.getInt("required_volunteers");
                    String dbStatus = rs.getString("status");

                    boolean detailsMatch = dbOrgId == organizationId
                            && expectedDescription.equals(dbDescription)
                            && expectedDate.equals(dbDate)
                            && expectedLocation.equals(dbLocation)
                            && dbVolunteers == expectedVolunteers;

                    if (detailsMatch) {
                        System.out.println("[PASS] Database verification succeeded with matching event details.");
                    } else {
                        System.out.println("[FAIL] Database event details did not match expected values.");
                    }

                    if ("OPEN".equals(dbStatus)) {
                        System.out.println("[PASS] Event default status in database is OPEN.");
                    } else {
                        System.out.println("[FAIL] Expected status OPEN, found: " + dbStatus);
                    }
                } else {
                    System.out.println("[FAIL] Event record not found in events table.");
                }
            }
        } catch (SQLException e) {
            System.out.println("[FAIL] Database verification error: " + e.getMessage());
        }
    }
}
