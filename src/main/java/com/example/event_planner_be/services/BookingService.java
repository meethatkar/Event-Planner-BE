package com.example.event_planner_be.services;


import com.example.event_planner_be.dto.BookingRequest;
import com.example.event_planner_be.dto.BookingResponse;
import com.example.event_planner_be.dto.PricePreviewResponse;
import com.example.event_planner_be.entitires.Booking;
import com.example.event_planner_be.entitires.Event;
import com.example.event_planner_be.entitires.User;
import com.example.event_planner_be.exceptions.BadRequestException;
import com.example.event_planner_be.exceptions.ResourceNotFoundException;
import com.example.event_planner_be.repositories.BookingRepository;
import com.example.event_planner_be.repositories.EventRepository;
import com.example.event_planner_be.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final PromoPricingService promoPricingService;
    private final WaitlistService waitlistService;
    private final NotificationService notificationService;

    @Transactional
    public BookingResponse createBooking(Long userId, BookingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (event.getStatus() != Event.Status.PUBLISHED) throw new BadRequestException("Event is not open for booking.");
        if (event.getEventDate().isBefore(LocalDateTime.now())) throw new BadRequestException("Cannot book a past event.");
        if (event.getAvailableSeats() < request.getQuantity()) throw new BadRequestException("Not enough seats. Please join the waitlist.");

        // Deduct seats (@Version on Event enforces optimistic locking)
        event.setAvailableSeats(event.getAvailableSeats() - request.getQuantity());
        eventRepository.save(event);

        PricePreviewResponse pricing = promoPricingService.applyAndRedeem(event, request.getQuantity(), request.getPromoCode());

        Booking saved = bookingRepository.save(Booking.builder()
                .confirmationCode("EVT-2026-" + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase())
                .user(user)
                .event(event)
                .quantity(request.getQuantity())
                .unitPrice(pricing.getUnitPrice())
                .discountAmount(pricing.getDiscountAmount())
                .finalPrice(pricing.getFinalPrice())
                .promoCodeUsed(pricing.getAppliedPromoCode())
                .status(Booking.Status.CONFIRMED)
                .checkedIn(false)
                .promotedFromWaitlist(false)
                .build());

        notificationService.send(user, event.getId(), "Booking Confirmed",
                "Booking " + saved.getConfirmationCode() + " for " + event.getTitle() + " is confirmed.");

        return BookingResponse.from(saved);
    }

    @Transactional
    public BookingResponse cancelBooking(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(userId)) throw new BadRequestException("You can only cancel your own bookings.");
        if (booking.getStatus() == Booking.Status.CANCELLED) throw new BadRequestException("Booking is already cancelled.");

        Event event = booking.getEvent();
        if (event.getEventDate().minusHours(2).isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Cancellation closed within 2 hours of event start.");
        }

        booking.setStatus(Booking.Status.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        bookingRepository.save(booking);

        event.setAvailableSeats(event.getAvailableSeats() + booking.getQuantity());
        waitlistService.promoteEligibleEntries(event);
        eventRepository.save(event);

        return BookingResponse.from(booking);
    }

    public List<BookingResponse> getMyBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(BookingResponse::from)
                .toList();
    }
}
