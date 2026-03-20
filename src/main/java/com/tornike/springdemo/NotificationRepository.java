package com.tornike.springdemo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notifications, Long> {



    //Give all notifications that are PENDING and nextRunAt
    @Query("""
            SELECT n FROM Notifications n
            WHERE n.status = :status
            AND (n.nextRunAt IS NULL OR n.nextRunAt <= :now)
            ORDER BY n.priority DESC, n.nextRunAt ASC
            """)
    List<Notifications> findReadyNotifications(
            @Param("status") Notifications.Status status,
            @Param("now") LocalDateTime now
    );



    //use this query as a mutex to prevent race conditions
    @Transactional
    @Modifying
    @Query("""
            UPDATE Notifications n
            SET n.status = 'PROCESSING',
            n.sentStartedAt = CURRENT_TIMESTAMP
            WHERE n.id = :id AND n.status = 'PENDING' 
            AND (n.nextRunAt IS NULL OR n.nextRunAt <= CURRENT_TIMESTAMP) 
            """)
    int processNotif(@Param("id") Long id);
}
