package com.tornike.springdemo;


import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@RestController
public class NotificationController {

    private final NotificationService notificationService;

    private final StringRedisTemplate redisTemplate;

    public NotificationController(NotificationService notificationService, StringRedisTemplate redisTemplate){
        this.notificationService = notificationService;
        this.redisTemplate = redisTemplate;
    }

    @PostMapping("/sendNotification")
    public Notifications sendNotif(@RequestBody Notifications notif){
        return notificationService.sendNotification(notif.getSender(), notif.getContent(), notif.getPriority());
    }


    //This is the endpoint that implements Redis API limiter
    @PostMapping("/tryCall")
    public ResponseEntity<Integer> callApi(int x, int y, @RequestBody Notifications sender){
        String key = "rediskey:" + sender.getSender();
        Long count = redisTemplate.opsForValue().increment(key);
        if(count != null && count == 1){
            redisTemplate.expire(key, 30, TimeUnit.SECONDS);
        }

        if(count != null && count > 5){
            return ResponseEntity.status(429)
                    .header("Retry-After", "30")
                    .body(0);
        }


        if(x >= 100 || y >= 100){
            System.out.println("Numbers provided are too large. 0 = error occured");
            return ResponseEntity.status(404).body(0);
        }
        return ResponseEntity.ok(x + y);
    }
}
