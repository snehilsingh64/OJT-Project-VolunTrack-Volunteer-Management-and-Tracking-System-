package service;

import java.util.ArrayList;
import java.util.List;

import dao.EventDAO;
import model.EventModel;

public class EventService {

    private final EventDAO eventDAO;

    public EventService() {
        this.eventDAO = new EventDAO();
    }

    /**
     * Validates event details and delegates event creation to EventDAO.
     */
    public boolean createEvent(EventModel event) {
        if (!isValidEventFields(event)) {
            return false;
        }

        return eventDAO.createEvent(event);
    }

    /**
     * Validates event details (including eventId) and delegates update to EventDAO.
     */
    public boolean updateEvent(EventModel event) {
        if (!isValidEventFields(event) || event.getEventId() <= 0) {
            return false;
        }

        return eventDAO.updateEvent(event);
    }

    /**
     * Validates the event ID and delegates deletion to EventDAO.
     */
    public boolean deleteEvent(int eventId) {
        if (eventId <= 0) {
            return false;
        }

        return eventDAO.deleteEvent(eventId);
    }

    /**
     * Retrieves all events for the given organization ID,
     * or returns an empty list if the ID is invalid.
     */
    public List<EventModel> getEventsByOrganization(int organizationId) {
        if (organizationId <= 0) {
            return new ArrayList<>();
        }

        return eventDAO.getEventsByOrganization(organizationId);
    }

    /**
     * Retrieves all events with OPEN status.
     */
    public List<EventModel> getOpenEvents() {
        return eventDAO.getOpenEvents();
    }

    private boolean isValidEventFields(EventModel event) {
        if (event == null) {
            return false;
        }

        if (event.getOrganizationId() <= 0) {
            return false;
        }

        if (event.getEventName() == null || event.getEventName().trim().isEmpty()) {
            return false;
        }

        if (event.getEventDate() == null) {
            return false;
        }

        return event.getRequiredVolunteers() > 0;
    }

}
