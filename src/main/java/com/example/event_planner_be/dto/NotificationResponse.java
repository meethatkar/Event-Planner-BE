package com.example.event_planner_be.dto;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationResponse {
    private Long id;
    private Long eventId;
    private String type;
    private String message;
    private Boolean isRead;
    private LocalDateTime createdAt;
}