package gov.rti.service;

import gov.rti.model.Notification;
import gov.rti.model.RTIRequest;
import gov.rti.model.User;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    Notification sendNotification(User user, RTIRequest request, String title, String message, String type);
    List<Notification> getUserNotifications(UUID userId);
    void markAsRead(UUID notificationId);
    long getUnreadCount(UUID userId);
}
