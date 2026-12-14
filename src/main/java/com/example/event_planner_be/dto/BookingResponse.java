package com.example.event_planner_be.dto;


import com.example.event_planner_be.entitires.Booking;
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


    public static BookingResponse from(Booking b) {
        return BookingResponse.builder()
                .id(b.getId())
                .confirmationCode(b.getConfirmationCode())
                .eventId(b.getEvent().getId())
                .eventTitle(b.getEvent().getTitle())
                .eventDate(b.getEvent().getEventDate())
                .venue(b.getEvent().getVenue())
                .quantity(b.getQuantity())
                .unitPrice(b.getUnitPrice())
                .discountAmount(b.getDiscountAmount())
                .finalPrice(b.getFinalPrice())
                .promoCodeUsed(b.getPromoCodeUsed())
                .status(b.getStatus().name())
                .checkedIn(b.getCheckedIn())
                .promotedFromWaitlist(b.getPromotedFromWaitlist())
                .createdAt(b.getCreatedAt())
                .build();
    }

}