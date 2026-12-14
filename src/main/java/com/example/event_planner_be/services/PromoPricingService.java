package com.example.event_planner_be.services;


import com.example.event_planner_be.dto.PricePreviewResponse;
import com.example.event_planner_be.entitires.Event;
import com.example.event_planner_be.entitires.PromoCode;
import com.example.event_planner_be.exceptions.BadRequestException;
import com.example.event_planner_be.exceptions.ResourceNotFoundException;
import com.example.event_planner_be.repositories.EventRepository;
import com.example.event_planner_be.repositories.PromoCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PromoPricingService {

    private final PromoCodeRepository promoCodeRepository;
    private final EventRepository eventRepository;

    public PricePreviewResponse previewPrice(Long eventId, Integer quantity, String rawPromoCode) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        return calculatePrice(event, quantity, rawPromoCode, false);
    }

    public PricePreviewResponse applyAndRedeem(Event event, Integer quantity, String rawPromoCode) {
        return calculatePrice(event, quantity, rawPromoCode, true);
    }

    private PricePreviewResponse calculatePrice(Event event, Integer quantity, String rawCode, boolean redeem) {
        BigDecimal subtotal = event.getTicketPrice().multiply(BigDecimal.valueOf(quantity));
        BigDecimal discount = BigDecimal.ZERO;
        String appliedCode = null;

        if (rawCode != null && !rawCode.isBlank()) {
            PromoCode promo = validatePromo(rawCode.trim(), event.getId(), quantity);
            discount = promo.getDiscountType() == PromoCode.DiscountType.PERCENTAGE
                    ? subtotal.multiply(promo.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                    : promo.getDiscountValue().min(subtotal);

            if (redeem) {
                promo.setCurrentUses(promo.getCurrentUses() + 1);
                promoCodeRepository.save(promo);
            }
            appliedCode = promo.getCode();
        }

        return PricePreviewResponse.builder()
                .unitPrice(event.getTicketPrice())
                .quantity(quantity)
                .subtotal(subtotal)
                .discountAmount(discount)
                .finalPrice(subtotal.subtract(discount).max(BigDecimal.ZERO))
                .appliedPromoCode(appliedCode)
                .build();
    }

    private PromoCode validatePromo(String code, Long eventId, Integer quantity) {
        PromoCode promo = promoCodeRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new BadRequestException("Invalid promo code: " + code));

        if (!Boolean.TRUE.equals(promo.getActive())) throw new BadRequestException("Promo code is inactive.");
        if (promo.getExpiresAt().isBefore(LocalDateTime.now())) throw new BadRequestException("Promo code has expired.");
        if (promo.getCurrentUses() >= promo.getMaxUses()) throw new BadRequestException("Promo usage limit reached.");
        if (quantity < promo.getMinQuantity()) throw new BadRequestException("Minimum " + promo.getMinQuantity() + " tickets required.");
        if (promo.getEvent() != null && !promo.getEvent().getId().equals(eventId)) {
            throw new BadRequestException("Promo code is not valid for this event.");
        }
        return promo;
    }
}
