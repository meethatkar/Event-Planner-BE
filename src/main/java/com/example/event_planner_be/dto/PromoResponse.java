package com.example.event_planner_be.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PromoResponse {
    private Long id;
    private String code;
    private String discountType;
    private BigDecimal discountValue;
    private Integer minQuantity;
    private Integer maxUses;
    private Integer currentUses;
    private LocalDateTime expiresAt;
    private Boolean active;
}