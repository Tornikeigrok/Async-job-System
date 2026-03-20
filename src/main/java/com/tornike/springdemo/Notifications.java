package com.tornike.springdemo;

import jakarta.persistence.*;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notifications {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(length = 255)
    private String sender;

    private LocalDateTime sentAt;
    private LocalDateTime sentStartedAt; //
    private LocalDateTime sentDoneAt;

    public enum Status{
        PENDING,
        PROCESSING,
        COMPLETED,
        REJECTED,
        APPROVED,
        FAILED
    }

    private int attempts;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Status status;

    @Column(columnDefinition = "TEXT")
    private String content;

    private int priority;

    private LocalDateTime nextRunAt;

    // REQUIRED empty constructor for JPA
    public Notifications() {}

    public Notifications(String sender, LocalDateTime sentAt, LocalDateTime sentStartedAt,
                         LocalDateTime sentDoneAt, Status status, String content, int priority,
                         LocalDateTime nextRunAt,
                         int attempts
    ) {
        this.sender = sender;
        this.sentAt = sentAt;
        this.sentStartedAt = sentStartedAt;
        this.sentDoneAt = sentDoneAt;
        this.status = status;
        this.content = content;
        this.priority = priority;
        this.attempts = attempts;
        this.nextRunAt = nextRunAt;
    }

    // ===== GETTERS =====
    public long getId() {
        return id;
    }

    public String getSender() {
        return sender;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public LocalDateTime getSentStartedAt() {
        return sentStartedAt;
    }

    public LocalDateTime getSentDoneAt() {
        return sentDoneAt;
    }

    public Status getStatus() {
        return status;
    }

    public String getContent() {
        return content;
    }

    public int getPriority() {
        return priority;
    }
    public int getAttempts(){
        return attempts;
    }
    public LocalDateTime getNextRunAt(){return nextRunAt;}

    // ===== SETTERS =====
    public void setId(long id) {
        this.id = id;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public void setSentStartedAt(LocalDateTime sentStartedAt) {
        this.sentStartedAt = sentStartedAt;
    }

    public void setSentDoneAt(LocalDateTime sentDoneAt) {
        this.sentDoneAt = sentDoneAt;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }
    public void setAttempts(int attempts){this.attempts = attempts;}
    public void setNextRunAt(LocalDateTime nextRunAt){this.nextRunAt = nextRunAt;}
}