package model;

import java.sql.Timestamp;

public class ApplicationModel {

    // Attributes
    private int applicationId;
    private int eventId;
    private int volunteerId;
    private Timestamp applicationDate;
    private String status;

    // Constructor
    public ApplicationModel(int applicationId, int eventId, int volunteerId,
            Timestamp applicationDate, String status) {

        this.applicationId = applicationId;
        this.eventId = eventId;
        this.volunteerId = volunteerId;
        this.applicationDate = applicationDate;
        this.status = status;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public int getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(int volunteerId) {
        this.volunteerId = volunteerId;
    }

    public Timestamp getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(Timestamp applicationDate) {
        this.applicationDate = applicationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
