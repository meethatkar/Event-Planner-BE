package com.example.event_planner_be.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateEventRequest {
    @NotBlank private String title;
    @NotBlank private String description;
    @NotBlank private String category;
    @NotBlank private String city;
    @NotBlank private String venue;
    private String coverImageUrl;
    @NotNull private LocalDateTime eventDate;
    @NotNull @DecimalMin("0.00") private BigDecimal ticketPrice;
    @NotNull @Min(1) private Integer totalCapacity;
    private String status; // PUBLISHED or CANCELLED
}
