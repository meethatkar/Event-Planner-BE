package com.example.event_planner_be.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WaitlistResponse {
    private Long id;
    private Long eventId;
    private String eventTitle;
    private String attendeeName;
    private Integer requestedQuantity;
    private String status;
    private Long queuePosition;
    private LocalDateTime createdAt;
    private LocalDateTime promotedAt;
}