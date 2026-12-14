package com.example.event_planner_be.services;

import com.example.event_planner_be.dto.WaitlistResponse;
import com.example.event_planner_be.entitires.Booking;
import com.example.event_planner_be.entitires.Event;
import com.example.event_planner_be.entitires.User;
import com.example.event_planner_be.entitires.WaitlistEntry;
import com.example.event_planner_be.exceptions.BadRequestException;
import com.example.event_planner_be.exceptions.ConflictException;
import com.example.event_planner_be.exceptions.ResourceNotFoundException;
import com.example.event_planner_be.repositories.BookingRepository;
import com.example.event_planner_be.repositories.EventRepository;
import com.example.event_planner_be.repositories.UserRepository;
import com.example.event_planner_be.repositories.WaitlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Transactional
    public WaitlistResponse joinWaitlist(String email, Long eventId, Integer requestedQuantity) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (event.getAvailableSeats() > 0) {
            throw new BadRequestException("Seats are still available; book directly instead");
        }
        if (waitlistRepository.existsByUserIdAndEventIdAndStatus(user.getId(), eventId, WaitlistEntry.Status.WAITING)) {
            throw new ConflictException("You are already on the waitlist for this event");
        }

        WaitlistEntry entry = waitlistRepository.save(WaitlistEntry.builder()
                .user(user)
                .event(event)
                .requestedQuantity(requestedQuantity)
                .status(WaitlistEntry.Status.WAITING)
                .build());

        long position = waitlistRepository.countByEventIdAndStatus(eventId, WaitlistEntry.Status.WAITING);
        return toResponse(entry, position);
    }

    public List<WaitlistResponse> getUserWaitlists(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return waitlistRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(entry -> {
                    long pos = 0;
                    if (entry.getStatus() == WaitlistEntry.Status.WAITING) {
                        var queue = waitlistRepository.findByEventIdAndStatusOrderByCreatedAtAsc(
                                entry.getEvent().getId(), WaitlistEntry.Status.WAITING);
                        for (int i = 0; i < queue.size(); i++) {
                            if (queue.get(i).getId().equals(entry.getId())) {
                                pos = i + 1;
                                break;
                            }
                        }
                    }
                    return toResponse(entry, pos);
                }).toList();
    }

    @Transactional
    public void leaveWaitlist(String email, Long waitlistId) {
        WaitlistEntry entry = waitlistRepository.findById(waitlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Waitlist entry not found"));
        if (!entry.getUser().getEmail().equals(email)) {
            throw new BadRequestException("Unauthorized to modify this waitlist entry");
        }
        if (entry.getStatus() != WaitlistEntry.Status.WAITING) {
            throw new BadRequestException("Waitlist entry is no longer active");
        }
        entry.setStatus(WaitlistEntry.Status.CANCELLED);
        waitlistRepository.save(entry);
    }

    public WaitlistResponse toResponse(WaitlistEntry w, long position) {
        return WaitlistResponse.builder()
                .id(w.getId())
                .eventId(w.getEvent().getId())
                .eventTitle(w.getEvent().getTitle())
                .attendeeName(w.getUser().getFullName())
                .requestedQuantity(w.getRequestedQuantity())
                .status(w.getStatus().name())
                .queuePosition(position)
                .createdAt(w.getCreatedAt())
                .promotedAt(w.getPromotedAt())
                .build();
    }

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
