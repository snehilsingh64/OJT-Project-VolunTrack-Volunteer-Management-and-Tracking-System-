import java.util.List;

import model.NotificationModel;
import notification.NotificationService;

public class NotificationManagementTest {

    public static void main(String[] args) {
        NotificationService notificationService = new NotificationService();

        // 1. Send a notification to user ID 1
        String user1Message = "Your application has been approved!";
        boolean sentUser1 = notificationService.sendNotification(1, user1Message);
        if (sentUser1) {
            System.out.println("[PASS] Notification sent to user ID 1.");
        } else {
            System.out.println("[FAIL] Failed to send notification to user ID 1.");
        }

        // 2. Send another notification to user ID 2
        String user2Message = "New volunteering event available.";
        boolean sentUser2 = notificationService.sendNotification(2, user2Message);
        if (sentUser2) {
            System.out.println("[PASS] Notification sent to user ID 2.");
        } else {
            System.out.println("[FAIL] Failed to send notification to user ID 2.");
        }

        // 3. Retrieve notifications for user ID 1 and verify only user 1's notification is returned
        List<NotificationModel> user1Notifications = notificationService.getNotifications(1);
        if (user1Notifications.size() == 1 && user1Notifications.get(0).getUserId() == 1) {
            System.out.println("[PASS] Retrieved only user ID 1's notification (count=1).");
        } else {
            System.out.println("[FAIL] Unexpected notifications returned for user ID 1 (count="
                    + user1Notifications.size() + ").");
            return;
        }

        // 4. Verify notification message and generated ID are correct
        NotificationModel n1 = user1Notifications.get(0);
        if (n1.getNotificationId() == 1
                && user1Message.equals(n1.getMessage())
                && n1.getCreatedAt() != null) {
            System.out.println("[PASS] Notification ID (" + n1.getNotificationId()
                    + ") and message verified: \"" + n1.getMessage() + "\"");
        } else {
            System.out.println("[FAIL] Notification ID or message mismatch (id="
                    + n1.getNotificationId() + ", message=" + n1.getMessage() + ").");
        }

        // 5. Verify invalid user IDs and blank messages are rejected
        boolean zeroUserRejected = !notificationService.sendNotification(0, "Valid message");
        boolean negativeUserRejected = !notificationService.sendNotification(-1, "Valid message");
        boolean nullMessageRejected = !notificationService.sendNotification(1, null);
        boolean emptyMessageRejected = !notificationService.sendNotification(1, "");
        boolean blankMessageRejected = !notificationService.sendNotification(1, "   ");
        boolean invalidGetEmpty = notificationService.getNotifications(0).isEmpty()
                && notificationService.getNotifications(-5).isEmpty();

        if (zeroUserRejected && negativeUserRejected && nullMessageRejected
                && emptyMessageRejected && blankMessageRejected && invalidGetEmpty) {
            System.out.println("[PASS] Invalid user IDs and null/blank messages were safely rejected.");
        } else {
            System.out.println("[FAIL] One or more invalid notification inputs were not rejected.");
        }
    }
}
