package com.tornike.springdemo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;


@Service
public class ExecuteNotifications {
    //We need to be able to have access to DB queries


    private final NotificationRepository notificationRepository;

    @Autowired
    private final RestClient restClient;

    public ExecuteNotifications(NotificationRepository notificationRepository, RestClient restClient) {
        this.notificationRepository = notificationRepository;
        this.restClient = restClient;
    }

    @Async
    public void sendNotifications(Notifications job) {
        try {
            job.setAttempts(job.getAttempts() + 1);
            job.setStatus(Notifications.Status.PROCESSING);
            job.setSentStartedAt(LocalDateTime.now());
            notificationRepository.save(job);

            try {
                //This is the actual work Thread does before marking a job COMPLETED
                System.out.println("API is about to be called now...");
                restClient.post() //res now returns RssponseEntity<Integer>
                        .uri("http://localhost:8081/tryCall?x={x}&y={y}", 10, 20)
                        .body(job)
                        .retrieve()
                        .toEntity(Integer.class); //Gives the response as integer

                System.out.println("Job has been COMPLETED");

                job.setStatus(Notifications.Status.COMPLETED);
                notificationRepository.save(job);

                //Any other status code other than 200 will go in CATCH block
            }catch (HttpClientErrorException.TooManyRequests e){
                //ttl returns null if it doesn't exist
                String ttl = e.getResponseHeaders().getFirst("Retry-After");//i.e. "30" seconds, must be converted
                System.out.println("Error occurred, RETRYING...");
                if(job.getAttempts() >= 3){
                    System.out.println("Tried 3 times. Marking job FAILED, execution STOPPED");
                    job.setStatus(Notifications.Status.FAILED);
                    notificationRepository.save(job);
                }
                else{
                    System.out.println("Marking this PENDING. This will RETRY after: " + ttl + " SECONDS");
                    job.setStatus(Notifications.Status.PENDING);
                    long delay = 30; //Fallback value
                    if(ttl != null) {
                       try{
                           delay = Long.parseLong(ttl);
                       }catch(NumberFormatException event){
                           System.out.println("TTL format is invalid OR Retry-After is not provided");
                       }
                    }
                    job.setNextRunAt(LocalDateTime.now().plusSeconds(delay));
                    notificationRepository.save(job);
                }
            }

        } catch (Exception e) { //This is RETRY section
            System.out.println("ERROR → retry later");
            if (job.getAttempts() >= 3) {
                System.out.println("Tried 3 times and FAILED. EXECUTION STOPPED. Last Catch");
                job.setStatus(Notifications.Status.FAILED);
            } else {
                System.out.println("Retrying");
                job.setStatus(Notifications.Status.PENDING);
                job.setNextRunAt(job.getNextRunAt().plusSeconds(7)); //Generic retry delay for any other error than 429
            }
        }
        notificationRepository.save(job);
    }
}
