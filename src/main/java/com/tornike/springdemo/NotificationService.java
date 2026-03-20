package com.tornike.springdemo;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
public class NotificationService {
    private final NotificationRepository notificationController;
    public NotificationService(NotificationRepository notificationController){
        this.notificationController = notificationController;
    }

    public Notifications sendNotification(String sender, String content, int priority){
        Notifications notif = new Notifications();
        notif.setSender(sender);
        notif.setContent(content);
        notif.setPriority(priority);

        notif.setSentAt(LocalDateTime.now());
        notif.setStatus(Notifications.Status.PENDING);
        return notificationController.save(notif);
    }
}
