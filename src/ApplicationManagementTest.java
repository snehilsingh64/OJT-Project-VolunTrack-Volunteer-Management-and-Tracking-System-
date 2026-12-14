import java.util.List;

import model.ApplicationModel;
import service.ApplicationService;

public class ApplicationManagementTest {

    public static void main(String[] args) {
        ApplicationService applicationService = new ApplicationService();

        // Existing database records in voluntrack:
        // events.event_id = 1 (status: OPEN)
        // users.user_id = 1 (role: VOLUNTEER)
        int existingEventId = 1;
        int existingVolunteerId = 1;

        // 1. Insert an application for an existing OPEN event using an existing volunteer user ID
        ApplicationModel newApplication = new ApplicationModel(0, existingEventId, existingVolunteerId, null, null);
        boolean applied = applicationService.applyForEvent(newApplication);

        if (applied) {
            System.out.println("[PASS] Application submitted for event_id=" + existingEventId
                    + " and volunteer_id=" + existingVolunteerId + ".");
        } else {
            System.out.println("[FAIL] Failed to submit application.");
            return;
        }

        // 2. Retrieve applications using the volunteer ID and confirm the new application appears
        List<ApplicationModel> volunteerApps = applicationService.getApplicationsByVolunteer(existingVolunteerId);
        ApplicationModel targetApp = null;
        for (ApplicationModel app : volunteerApps) {
            if (app.getEventId() == existingEventId && app.getVolunteerId() == existingVolunteerId) {
                if (targetApp == null || app.getApplicationId() > targetApp.getApplicationId()) {
                    targetApp = app;
                }
            }
        }

        if (targetApp != null) {
            System.out.println("[PASS] Application found via getApplicationsByVolunteer() (application_id="
                    + targetApp.getApplicationId() + ", status=" + targetApp.getStatus() + ").");
        } else {
            System.out.println("[FAIL] Application not found via getApplicationsByVolunteer().");
            return;
        }

        int applicationId = targetApp.getApplicationId();

        // 3. Retrieve applications using the event ID and confirm the new application appears
        List<ApplicationModel> eventApps = applicationService.getApplicationsByEvent(existingEventId);
        ApplicationModel foundInEventApps = findByApplicationId(eventApps, applicationId);
        if (foundInEventApps != null) {
            System.out.println("[PASS] Application ID " + applicationId + " found via getApplicationsByEvent().");
        } else {
            System.out.println("[FAIL] Application ID " + applicationId + " not found via getApplicationsByEvent().");
            return;
        }

        // 4. Approve the application and verify its status is APPROVED
        boolean approved = applicationService.approveApplication(applicationId);
        ApplicationModel afterApprove = findByApplicationId(
                applicationService.getApplicationsByEvent(existingEventId), applicationId);

        if (approved && afterApprove != null && "APPROVED".equals(afterApprove.getStatus())) {
            System.out.println("[PASS] Application ID " + applicationId + " approved (status=APPROVED).");
        } else {
            String currentStatus = (afterApprove != null) ? afterApprove.getStatus() : "null";
            System.out.println("[FAIL] Application approval failed (approved=" + approved
                    + ", status=" + currentStatus + ").");
        }

        // 5. Reject the application and verify its status is REJECTED
        boolean rejected = applicationService.rejectApplication(applicationId);
        ApplicationModel afterReject = findByApplicationId(
                applicationService.getApplicationsByEvent(existingEventId), applicationId);

        if (rejected && afterReject != null && "REJECTED".equals(afterReject.getStatus())) {
            System.out.println("[PASS] Application ID " + applicationId + " rejected (status=REJECTED).");
        } else {
            String currentStatus = (afterReject != null) ? afterReject.getStatus() : "null";
            System.out.println("[FAIL] Application rejection failed (rejected=" + rejected
                    + ", status=" + currentStatus + ").");
        }
    }

    private static ApplicationModel findByApplicationId(List<ApplicationModel> applications, int applicationId) {
        for (ApplicationModel app : applications) {
            if (app.getApplicationId() == applicationId) {
                return app;
            }
        }
        return null;
    }
}
