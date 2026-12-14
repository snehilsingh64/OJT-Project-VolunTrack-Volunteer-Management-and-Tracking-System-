package notification;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.NotificationModel;

public class NotificationService {

    private final List<NotificationModel> notifications;
    private int nextNotificationId;

    public NotificationService() {
        this.notifications = new ArrayList<>();
        this.nextNotificationId = 1;
    }

    /**
     * Validates inputs, creates a NotificationModel with an auto-incremented ID
     * and current timestamp, and stores it in memory.
     */
    public boolean sendNotification(int userId, String message) {
        if (userId <= 0 || message == null || message.trim().isEmpty()) {
            return false;
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        NotificationModel notification = new NotificationModel(
                nextNotificationId++,
                userId,
                message.trim(),
                now);

        notifications.add(notification);
        return true;
    }

    /**
     * Returns all notifications belonging to the given user ID,
     * or an empty list if the user ID is invalid.
     */
    public List<NotificationModel> getNotifications(int userId) {
        List<NotificationModel> userNotifications = new ArrayList<>();
        if (userId <= 0) {
            return userNotifications;
        }

        for (NotificationModel notification : notifications) {
            if (notification.getUserId() == userId) {
                userNotifications.add(notification);
            }
        }

        return userNotifications;
    }

}
