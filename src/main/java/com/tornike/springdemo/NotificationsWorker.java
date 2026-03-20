package com.tornike.springdemo;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
@Transactional
@Component
public class NotificationsWorker {
    private final NotificationRepository notificationController;

    private final ExecuteNotifications executeNotifications;
    public NotificationsWorker(NotificationRepository notificationController, ExecuteNotifications executeNotifications){
        this.notificationController = notificationController;
        this.executeNotifications = executeNotifications;
    }

    //Thread worker that runs every 5 seconds and executes jobs concurrently
    @Scheduled(fixedDelay = 4000)
    public void processNotifications() throws Exception{
        //get the list of all pending notifications
        List<Notifications> notifList = notificationController.
                findReadyNotifications(
                        Notifications.Status.PENDING,
                        LocalDateTime.now());

        System.out.println("Checking for notifications in the pool: # " + notifList.size());

        //check if its empty
        if(notifList.isEmpty()){
            System.out.println("Queue is empty, not pending jobs");
            return;
        }

        //Get each notification and send them concurrently
        for(Notifications job: notifList){
            //Ensure only 1 thread takes one job - prevents Race Conditons
            int result = notificationController.processNotif(job.getId());

            System.out.println("Acquire the job " + job.getId());
            if(result == 0){
                System.out.println("Thread sees 0 and cannot grab it as other thread is already executing this");
                continue;
            }

            System.out.println("Job: " + job.getId() + " is being processed");
            executeNotifications.sendNotifications(job);
        }

    }
}
