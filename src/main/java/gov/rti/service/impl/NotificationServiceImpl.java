package gov.rti.service.impl;

import gov.rti.model.Notification;
import gov.rti.model.RTIRequest;
import gov.rti.model.User;
import gov.rti.repository.NotificationRepository;
import gov.rti.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public Notification sendNotification(User user, RTIRequest request, String title, String message, String type) {
        Notification notification = new Notification(user, request, title, message, type != null ? type : "INFO");
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getUserNotifications(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public void markAsRead(UUID notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setIsRead(true);
            notificationRepository.save(n);
        });
    }

    @Override
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }
}
