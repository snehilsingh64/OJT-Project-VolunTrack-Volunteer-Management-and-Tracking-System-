package service;

import java.util.ArrayList;
import java.util.List;

import dao.ApplicationDAO;
import model.ApplicationModel;

public class ApplicationService {

    private final ApplicationDAO applicationDAO;

    public ApplicationService() {
        this.applicationDAO = new ApplicationDAO();
    }

    /**
     * Validates application details and delegates submission to ApplicationDAO.
     */
    public boolean applyForEvent(ApplicationModel application) {
        if (application == null
                || application.getEventId() <= 0
                || application.getVolunteerId() <= 0) {
            return false;
        }

        return applicationDAO.applyForEvent(application);
    }

    /**
     * Retrieves all applications submitted by the given volunteer ID,
     * or returns an empty list if the ID is invalid.
     */
    public List<ApplicationModel> getApplicationsByVolunteer(int volunteerId) {
        if (volunteerId <= 0) {
            return new ArrayList<>();
        }

        return applicationDAO.getApplicationsByVolunteer(volunteerId);
    }

    /**
     * Retrieves all applications for the given event ID,
     * or returns an empty list if the ID is invalid.
     */
    public List<ApplicationModel> getApplicationsByEvent(int eventId) {
        if (eventId <= 0) {
            return new ArrayList<>();
        }

        return applicationDAO.getApplicationsByEvent(eventId);
    }

    /**
     * Approves a volunteer application by updating its status to APPROVED.
     */
    public boolean approveApplication(int applicationId) {
        if (applicationId <= 0) {
            return false;
        }

        return applicationDAO.updateApplicationStatus(applicationId, "APPROVED");
    }

    /**
     * Rejects a volunteer application by updating its status to REJECTED.
     */
    public boolean rejectApplication(int applicationId) {
        if (applicationId <= 0) {
            return false;
        }

        return applicationDAO.updateApplicationStatus(applicationId, "REJECTED");
    }

}
