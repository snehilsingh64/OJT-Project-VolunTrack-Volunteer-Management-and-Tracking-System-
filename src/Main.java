import java.sql.Date;
import java.util.List;
import java.util.Scanner;

import model.ApplicationModel;
import model.EventModel;
import model.NotificationModel;
import model.OrganizationModel;
import model.UserModel;
import notification.NotificationService;
import service.ApplicationService;
import service.EventService;
import service.OrganizationService;
import service.UserService;

public class Main {

    private static final UserService userService = new UserService();
    private static final OrganizationService organizationService = new OrganizationService();
    private static final EventService eventService = new EventService();
    private static final ApplicationService applicationService = new ApplicationService();
    private static final NotificationService notificationService = new NotificationService();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("==========================================");
        System.out.println("  Welcome to VolunTrack Management System ");
        System.out.println("==========================================");

        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Register as Volunteer");
            System.out.println("2. Register as Organization");
            System.out.println("3. Login");
            System.out.println("4. Exit");

            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    handleVolunteerRegistration(scanner);
                    break;
                case 2:
                    handleOrganizationRegistration(scanner);
                    break;
                case 3:
                    handleLogin(scanner);
                    break;
                case 4:
                    running = false;
                    System.out.println("Exiting VolunTrack. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 4.");
                    break;
            }
        }

        scanner.close();
    }

    // ==================== Registration & Login ====================

    private static void handleVolunteerRegistration(Scanner scanner) {
        System.out.println("\n--- Volunteer Registration ---");
        System.out.print("Full Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("Registration failed: Name, email, and password are required.");
            return;
        }

        UserModel volunteer = new UserModel(0, name, email, password, "VOLUNTEER");
        boolean registered = userService.registerUser(volunteer);

        if (registered) {
            System.out.println("Volunteer registered successfully! You can now log in.");
        } else {
            System.out.println("Volunteer registration failed. The email may already be in use.");
        }
    }

    private static void handleOrganizationRegistration(Scanner scanner) {
        System.out.println("\n--- Organization Registration ---");
        System.out.print("Contact Person Name: ");
        String name = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        System.out.print("Organization Name: ");
        String orgName = scanner.nextLine();

        System.out.print("Contact Number (optional): ");
        String contactNumber = scanner.nextLine();

        System.out.print("Address (optional): ");
        String address = scanner.nextLine();

        boolean registered = organizationService.registerOrganization(
                name, email, password, orgName, contactNumber, address);

        if (registered) {
            System.out.println("Organization registered successfully! Status is PENDING admin approval.");
        } else {
            System.out.println("Organization registration failed. Check required fields or email uniqueness.");
        }
    }

    private static void handleLogin(Scanner scanner) {
        System.out.println("\n--- Login ---");
        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        UserModel user = userService.loginUser(email, password);
        if (user == null) {
            System.out.println("Login failed: Invalid email or password.");
            return;
        }

        System.out.println("Login successful! Welcome, " + user.getName() + " (" + user.getRole() + ").");

        String role = user.getRole();
        if ("ADMIN".equalsIgnoreCase(role)) {
            showAdminMenu(scanner);
        } else if ("ORGANIZATION".equalsIgnoreCase(role)) {
            showOrganizationMenu(scanner, user);
        } else if ("VOLUNTEER".equalsIgnoreCase(role)) {
            showVolunteerMenu(scanner, user);
        } else {
            System.out.println("Unsupported user role: " + role);
        }
    }

    // ==================== Admin Menu ====================

    private static void showAdminMenu(Scanner scanner) {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. View Pending Organizations");
            System.out.println("2. Approve Organization");
            System.out.println("3. Reject Organization");
            System.out.println("4. Logout");

            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    viewPendingOrganizations();
                    break;
                case 2:
                    approveOrganization(scanner);
                    break;
                case 3:
                    rejectOrganization(scanner);
                    break;
                case 4:
                    loggedIn = false;
                    System.out.println("Logged out from Admin account.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 4.");
                    break;
            }
        }
    }

    private static void viewPendingOrganizations() {
        List<OrganizationModel> pending = organizationService.getPendingOrganizations();
        if (pending.isEmpty()) {
            System.out.println("No pending organizations found.");
            return;
        }

        System.out.println("\nPending Organizations:");
        for (OrganizationModel org : pending) {
            System.out.println("ID: " + org.getOrganizationId()
                    + " | Name: " + org.getOrganizationName()
                    + " | Contact: " + org.getContactNumber()
                    + " | Address: " + org.getAddress()
                    + " | Status: " + org.getVerificationStatus());
        }
    }

    private static void approveOrganization(Scanner scanner) {
        int orgId = readInt(scanner, "Enter Organization ID to approve: ");
        if (orgId <= 0) {
            System.out.println("Invalid organization ID.");
            return;
        }

        int orgUserId = findPendingOrganizationUserId(orgId);
        if (organizationService.approveOrganization(orgId)) {
            System.out.println("Organization ID " + orgId + " has been APPROVED.");
            if (orgUserId > 0) {
                notificationService.sendNotification(orgUserId,
                        "Your organization (ID: " + orgId + ") has been APPROVED by Admin.");
            }
        } else {
            System.out.println("Failed to approve organization. Check the Organization ID.");
        }
    }

    private static void rejectOrganization(Scanner scanner) {
        int orgId = readInt(scanner, "Enter Organization ID to reject: ");
        if (orgId <= 0) {
            System.out.println("Invalid organization ID.");
            return;
        }

        int orgUserId = findPendingOrganizationUserId(orgId);
        if (organizationService.rejectOrganization(orgId)) {
            System.out.println("Organization ID " + orgId + " has been REJECTED.");
            if (orgUserId > 0) {
                notificationService.sendNotification(orgUserId,
                        "Your organization (ID: " + orgId + ") has been REJECTED by Admin.");
            }
        } else {
            System.out.println("Failed to reject organization. Check the Organization ID.");
        }
    }

    private static int findPendingOrganizationUserId(int orgId) {
        List<OrganizationModel> pending = organizationService.getPendingOrganizations();
        for (OrganizationModel org : pending) {
            if (org.getOrganizationId() == orgId) {
                return org.getUserId();
            }
        }
        return -1;
    }

    // ==================== Organization Menu ====================

    private static void showOrganizationMenu(Scanner scanner, UserModel user) {
        OrganizationModel org = organizationService.getOrganizationByUserId(user.getUserId());
        if (org == null) {
            System.out.println("Organization profile not found for this user.");
            return;
        }

        String status = org.getVerificationStatus();
        if (!"APPROVED".equalsIgnoreCase(status)) {
            System.out.println("\nYour organization '" + org.getOrganizationName()
                    + "' currently has verification status: " + status + ".");
            if ("PENDING".equalsIgnoreCase(status)) {
                System.out.println("Please wait for an Admin to approve your organization before managing events.");
            } else {
                System.out.println("Your organization was rejected and cannot access event management features.");
            }
            return;
        }

        boolean loggedIn = true;
        int orgId = org.getOrganizationId();

        while (loggedIn) {
            System.out.println("\n--- Organization Menu (" + org.getOrganizationName() + ") ---");
            System.out.println("1. Create Event");
            System.out.println("2. View My Events");
            System.out.println("3. Update Event");
            System.out.println("4. Delete Event");
            System.out.println("5. View Applications for an Event");
            System.out.println("6. Approve Application");
            System.out.println("7. Reject Application");
            System.out.println("8. View Notifications");
            System.out.println("9. Logout");

            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    createEvent(scanner, orgId);
                    break;
                case 2:
                    viewMyEvents(orgId);
                    break;
                case 3:
                    updateEvent(scanner, orgId);
                    break;
                case 4:
                    deleteEvent(scanner, orgId);
                    break;
                case 5:
                    viewApplicationsForEvent(scanner, orgId);
                    break;
                case 6:
                    reviewApplication(scanner, orgId, true);
                    break;
                case 7:
                    reviewApplication(scanner, orgId, false);
                    break;
                case 8:
                    viewNotifications(user.getUserId());
                    break;
                case 9:
                    loggedIn = false;
                    System.out.println("Logged out from Organization account.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 9.");
                    break;
            }
        }
    }

    private static void createEvent(Scanner scanner, int orgId) {
        System.out.println("\n--- Create Event ---");
        System.out.print("Event Name: ");
        String eventName = scanner.nextLine();

        System.out.print("Description: ");
        String description = scanner.nextLine();

        Date eventDate = readDate(scanner, "Event Date (YYYY-MM-DD): ");
        if (eventDate == null) {
            return;
        }

        System.out.print("Location: ");
        String location = scanner.nextLine();

        int requiredVolunteers = readInt(scanner, "Required Volunteers: ");

        EventModel event = new EventModel(
                0, orgId, eventName, description, eventDate, location, requiredVolunteers, null);

        if (eventService.createEvent(event)) {
            System.out.println("Event created successfully!");
        } else {
            System.out.println("Failed to create event. Please check your input values.");
        }
    }

    private static void viewMyEvents(int orgId) {
        List<EventModel> events = eventService.getEventsByOrganization(orgId);
        if (events.isEmpty()) {
            System.out.println("No events found for your organization.");
            return;
        }

        System.out.println("\nMy Organization Events:");
        for (EventModel event : events) {
            System.out.println("ID: " + event.getEventId()
                    + " | Name: " + event.getEventName()
                    + " | Date: " + event.getEventDate()
                    + " | Location: " + event.getLocation()
                    + " | Volunteers Needed: " + event.getRequiredVolunteers()
                    + " | Status: " + event.getStatus());
        }
    }

    private static void updateEvent(Scanner scanner, int orgId) {
        int eventId = readInt(scanner, "Enter Event ID to update: ");
        if (!isEventOwnedByOrganization(eventId, orgId)) {
            System.out.println("Event not found or does not belong to your organization.");
            return;
        }

        System.out.print("New Event Name: ");
        String eventName = scanner.nextLine();

        System.out.print("New Description: ");
        String description = scanner.nextLine();

        Date eventDate = readDate(scanner, "New Event Date (YYYY-MM-DD): ");
        if (eventDate == null) {
            return;
        }

        System.out.print("New Location: ");
        String location = scanner.nextLine();

        int requiredVolunteers = readInt(scanner, "New Required Volunteers: ");

        EventModel updatedEvent = new EventModel(
                eventId, orgId, eventName, description, eventDate, location, requiredVolunteers, null);

        if (eventService.updateEvent(updatedEvent)) {
            System.out.println("Event updated successfully!");
        } else {
            System.out.println("Failed to update event. Please check your input values.");
        }
    }

    private static void deleteEvent(Scanner scanner, int orgId) {
        int eventId = readInt(scanner, "Enter Event ID to delete: ");
        if (!isEventOwnedByOrganization(eventId, orgId)) {
            System.out.println("Event not found or does not belong to your organization.");
            return;
        }

        if (eventService.deleteEvent(eventId)) {
            System.out.println("Event deleted successfully!");
        } else {
            System.out.println("Failed to delete event. It may have existing volunteer applications.");
        }
    }

    private static void viewApplicationsForEvent(Scanner scanner, int orgId) {
        int eventId = readInt(scanner, "Enter Event ID to view applications: ");
        if (!isEventOwnedByOrganization(eventId, orgId)) {
            System.out.println("Event not found or does not belong to your organization.");
            return;
        }

        List<ApplicationModel> applications = applicationService.getApplicationsByEvent(eventId);
        if (applications.isEmpty()) {
            System.out.println("No applications found for Event ID " + eventId + ".");
            return;
        }

        System.out.println("\nApplications for Event ID " + eventId + ":");
        for (ApplicationModel app : applications) {
            System.out.println("Application ID: " + app.getApplicationId()
                    + " | Volunteer ID: " + app.getVolunteerId()
                    + " | Applied At: " + app.getApplicationDate()
                    + " | Status: " + app.getStatus());
        }
    }

    private static void reviewApplication(Scanner scanner, int orgId, boolean approve) {
        String action = approve ? "approve" : "reject";
        int applicationId = readInt(scanner, "Enter Application ID to " + action + ": ");
        if (applicationId <= 0) {
            System.out.println("Invalid application ID.");
            return;
        }

        if (!isApplicationOwnedByOrganization(applicationId, orgId)) {
            System.out.println("Application not found or does not belong to your organization's events.");
            return;
        }

        boolean success = approve
                ? applicationService.approveApplication(applicationId)
                : applicationService.rejectApplication(applicationId);

        if (success) {
            System.out.println("Application ID " + applicationId + " has been "
                    + (approve ? "APPROVED." : "REJECTED."));
        } else {
            System.out.println("Failed to " + action + " application. Check the Application ID.");
        }
    }

    private static boolean isApplicationOwnedByOrganization(int applicationId, int orgId) {
        List<EventModel> orgEvents = eventService.getEventsByOrganization(orgId);
        for (EventModel event : orgEvents) {
            List<ApplicationModel> applications = applicationService.getApplicationsByEvent(event.getEventId());
            for (ApplicationModel app : applications) {
                if (app.getApplicationId() == applicationId) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isEventOwnedByOrganization(int eventId, int orgId) {
        if (eventId <= 0) {
            return false;
        }
        List<EventModel> events = eventService.getEventsByOrganization(orgId);
        for (EventModel event : events) {
            if (event.getEventId() == eventId) {
                return true;
            }
        }
        return false;
    }

    // ==================== Volunteer Menu ====================

    private static void showVolunteerMenu(Scanner scanner, UserModel user) {
        boolean loggedIn = true;
        int volunteerId = user.getUserId();

        while (loggedIn) {
            System.out.println("\n--- Volunteer Menu (" + user.getName() + ") ---");
            System.out.println("1. View Open Events");
            System.out.println("2. Apply for Event");
            System.out.println("3. View My Applications");
            System.out.println("4. View Notifications");
            System.out.println("5. Logout");

            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    viewOpenEvents();
                    break;
                case 2:
                    applyForEvent(scanner, volunteerId);
                    break;
                case 3:
                    viewMyApplications(volunteerId);
                    break;
                case 4:
                    viewNotifications(volunteerId);
                    break;
                case 5:
                    loggedIn = false;
                    System.out.println("Logged out from Volunteer account.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 5.");
                    break;
            }
        }
    }

    private static void viewOpenEvents() {
        List<EventModel> openEvents = eventService.getOpenEvents();
        if (openEvents.isEmpty()) {
            System.out.println("No open events are currently available.");
            return;
        }

        System.out.println("\nOpen Events:");
        for (EventModel event : openEvents) {
            System.out.println("ID: " + event.getEventId()
                    + " | Org ID: " + event.getOrganizationId()
                    + " | Name: " + event.getEventName()
                    + " | Date: " + event.getEventDate()
                    + " | Location: " + event.getLocation()
                    + " | Volunteers Needed: " + event.getRequiredVolunteers());
        }
    }

    private static void applyForEvent(Scanner scanner, int volunteerId) {
        int eventId = readInt(scanner, "Enter Event ID to apply for: ");
        if (eventId <= 0) {
            System.out.println("Invalid event ID.");
            return;
        }

        ApplicationModel application = new ApplicationModel(0, eventId, volunteerId, null, null);
        if (applicationService.applyForEvent(application)) {
            System.out.println("Application submitted successfully!");
        } else {
            System.out.println("Failed to submit application. Check the Event ID or whether you already applied.");
        }
    }

    private static void viewMyApplications(int volunteerId) {
        List<ApplicationModel> applications = applicationService.getApplicationsByVolunteer(volunteerId);
        if (applications.isEmpty()) {
            System.out.println("You have not submitted any applications yet.");
            return;
        }

        System.out.println("\nMy Applications:");
        for (ApplicationModel app : applications) {
            System.out.println("Application ID: " + app.getApplicationId()
                    + " | Event ID: " + app.getEventId()
                    + " | Applied At: " + app.getApplicationDate()
                    + " | Status: " + app.getStatus());
        }
    }

    // ==================== Shared Helpers ====================

    private static void viewNotifications(int userId) {
        List<NotificationModel> notifications = notificationService.getNotifications(userId);
        if (notifications.isEmpty()) {
            System.out.println("No notifications found.");
            return;
        }

        System.out.println("\nYour Notifications:");
        for (NotificationModel notification : notifications) {
            System.out.println("[" + notification.getCreatedAt() + "] #"
                    + notification.getNotificationId() + ": " + notification.getMessage());
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered.");
            return -1;
        }
    }

    private static Date readDate(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Date.valueOf(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            return null;
        }
    }

}
