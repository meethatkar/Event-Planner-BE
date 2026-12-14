package com.example.event_planner_be.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WaitlistRequest {
    @NotNull @Min(1) @Max(4) private Integer requestedQuantity;
}