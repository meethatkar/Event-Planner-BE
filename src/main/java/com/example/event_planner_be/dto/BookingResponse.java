package com.example.event_planner_be.dto;


import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookingResponse {
    private Long id;
    private String confirmationCode;
    private Long eventId;
    private String eventTitle;
    private LocalDateTime eventDate;
    private String venue;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal discountAmount;
    private BigDecimal finalPrice;
    private String promoCodeUsed;
    private String status;
    private Boolean checkedIn;
    private Boolean promotedFromWaitlist;
    private LocalDateTime createdAt;
}
