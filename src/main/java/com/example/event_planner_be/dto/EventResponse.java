package com.example.event_planner_be.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String city;
    private String venue;
    private String coverImageUrl;
    private LocalDateTime eventDate;
    private BigDecimal ticketPrice;
    private Integer totalCapacity;
    private Integer availableSeats;
    private String status;
    private String organizerName;
}