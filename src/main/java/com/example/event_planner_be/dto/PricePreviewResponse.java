package com.example.event_planner_be.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PricePreviewResponse {
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal finalPrice;
    private String appliedPromoCode;
}
