package com.example.ecommerce_be.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String title;

    private String content;

    private LocalDateTime sentAt;

    @Enumerated(EnumType.STRING)
    private Status status = Status.UNREAD;

    public enum Status {
        UNREAD,
        READ
    }

    @PrePersist
    public void prePersist() {
        this.sentAt = LocalDateTime.now();
    }
}
