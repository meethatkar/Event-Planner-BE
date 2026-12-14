package com.example.event_planner_be.services;

import com.example.event_planner_be.entitires.Booking;
import com.example.event_planner_be.entitires.Event;
import com.example.event_planner_be.entitires.WaitlistEntry;
import com.example.event_planner_be.repositories.BookingRepository;
import com.example.event_planner_be.repositories.WaitlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WaitlistService {

    private final WaitlistRepository waitlistRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    // Called inside BookingService.cancelBooking's @Transactional block
    public void promoteEligibleEntries(Event event) {
        List<WaitlistEntry> queue = waitlistRepository
                .findByEventIdAndStatusOrderByCreatedAtAsc(event.getId(), WaitlistEntry.Status.WAITING);

        for (WaitlistEntry entry : queue) {
            if (event.getAvailableSeats() <= 0) break;
            if (entry.getRequestedQuantity() > event.getAvailableSeats()) continue;

            event.setAvailableSeats(event.getAvailableSeats() - entry.getRequestedQuantity());

            Booking promoted = bookingRepository.save(Booking.builder()
                    .confirmationCode("EVT-2026-" + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase())
                    .user(entry.getUser())
                    .event(event)
                    .quantity(entry.getRequestedQuantity())
                    .unitPrice(event.getTicketPrice())
                    .discountAmount(BigDecimal.ZERO)
                    .finalPrice(event.getTicketPrice().multiply(BigDecimal.valueOf(entry.getRequestedQuantity())))
                    .status(Booking.Status.CONFIRMED)
                    .checkedIn(false)
                    .promotedFromWaitlist(true)
                    .build());

            entry.setStatus(WaitlistEntry.Status.PROMOTED);
            entry.setPromotedAt(LocalDateTime.now());
            waitlistRepository.save(entry);

            notificationService.send(
                    entry.getUser(),
                    event.getId(),
                    "Promoted from Waitlist!",
                    "A spot opened for " + event.getTitle() + ". Code: " + promoted.getConfirmationCode()
            );
        }
    }
}
