package com.example.event_planner_be.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RosterResponse {
    private Long eventId;
    private String eventTitle;
    private Integer totalCapacity;
    private Integer availableSeats;
    private List<BookingResponse> bookings;
    private List<WaitlistResponse> waitlist;
}