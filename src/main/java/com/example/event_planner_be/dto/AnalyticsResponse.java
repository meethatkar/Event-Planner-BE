package com.example.event_planner_be.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AnalyticsResponse {
    private Long totalEvents;
    private Long totalTicketsSold;
    private BigDecimal grossRevenue;
    private Double averageFillRate;
}