package com.example.event_planner_be.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRequest {
    @NotNull(message = "Event ID is required")
    private Long eventId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Minimum 1 ticket required")
    @Max(value = 4, message = "Maximum 4 tickets allowed per booking")
    private Integer quantity;

    private String promoCode; // optional
}
