package com.example.event_planner_be.dto;

import com.example.event_planner_be.entitires.PromoCode;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreatePromoRequest {
    @NotBlank private String code;
    @NotNull private PromoCode.DiscountType discountType;
    @NotNull @DecimalMin("0.01") private BigDecimal discountValue;
    @Min(1) private Integer minQuantity = 1;
    @Min(1) private Integer maxUses = 100;
    @NotNull private LocalDateTime expiresAt;
    private boolean global = false;
}
