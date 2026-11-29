package com.studentresult.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** null = system wide activity (shown to admin) */
    @ManyToOne @JoinColumn(name = "user_id")
    private User user;
    @Column(nullable = false, length = 500)
    private String message;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    private boolean seen = false;
}
