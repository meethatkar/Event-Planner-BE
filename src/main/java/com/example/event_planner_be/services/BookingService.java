package com.example.event_planner_be.services;

import com.example.event_planner_be.dto.AnalyticsResponse;
import com.example.event_planner_be.dto.BookingRequest;
import com.example.event_planner_be.dto.BookingResponse;
import com.example.event_planner_be.dto.PricePreviewResponse;
import com.example.event_planner_be.dto.RosterResponse;
import com.example.event_planner_be.dto.WaitlistResponse;
import com.example.event_planner_be.entitires.Booking;
import com.example.event_planner_be.entitires.Event;
import com.example.event_planner_be.entitires.User;
import com.example.event_planner_be.entitires.WaitlistEntry;
import com.example.event_planner_be.exceptions.BadRequestException;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final WaitlistRepository waitlistRepository;
    private final PricingService pricingService;
    private final WaitlistService waitlistService;
    private final NotificationService notificationService;

    @Transactional
    public BookingResponse createBooking(String email, BookingRequest request) {
        User user = getUserByEmail(email);
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (event.getStatus() != Event.Status.PUBLISHED) throw new BadRequestException("Event is not open for booking.");
        if (event.getEventDate().isBefore(LocalDateTime.now())) throw new BadRequestException("Cannot book a past event.");
        if (event.getAvailableSeats() < request.getQuantity()) throw new BadRequestException("Not enough seats. Please join the waitlist.");

        // Deduct seats (@Version on Event enforces optimistic locking)
        event.setAvailableSeats(event.getAvailableSeats() - request.getQuantity());
        eventRepository.save(event);

        PricePreviewResponse pricing = pricingService.applyAndRedeem(event, request.getQuantity(), request.getPromoCode());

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

        return toResponse(saved);
    }

    @Transactional
    public BookingResponse cancelBooking(String email, Long bookingId) {
        User user = getUserByEmail(email);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) throw new BadRequestException("You can only cancel your own bookings.");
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

        return toResponse(booking);
    }

    public List<BookingResponse> getUserBookings(String email) {
        User user = getUserByEmail(email);
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toResponse).toList();
    }

    public RosterResponse getEventRoster(String organizerEmail, Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getOrganizer().getEmail().equals(organizerEmail)) {
            throw new BadRequestException("Unauthorized access to event roster");
        }
        var bookings = bookingRepository.findByEventIdOrderByCreatedAtDesc(eventId)
                .stream().map(this::toResponse).toList();
        var queue = waitlistRepository.findByEventIdAndStatusOrderByCreatedAtAsc(eventId, WaitlistEntry.Status.WAITING);
        List<WaitlistResponse> waitlistResponses = new ArrayList<>();
        for (int i = 0; i < queue.size(); i++) {
            waitlistResponses.add(waitlistService.toResponse(queue.get(i), i + 1));
        }
        return RosterResponse.builder()
                .eventId(event.getId())
                .eventTitle(event.getTitle())
                .totalCapacity(event.getTotalCapacity())
                .availableSeats(event.getAvailableSeats())
                .bookings(bookings)
                .waitlist(waitlistResponses)
                .build();
    }

    @Transactional
    public BookingResponse toggleCheckIn(String organizerEmail, Long eventId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!booking.getEvent().getId().equals(eventId) ||
                !booking.getEvent().getOrganizer().getEmail().equals(organizerEmail)) {
            throw new BadRequestException("Unauthorized check-in action");
        }
        if (booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new BadRequestException("Cannot check in a cancelled booking");
        }
        booking.setCheckedIn(!Boolean.TRUE.equals(booking.getCheckedIn()));
        return toResponse(bookingRepository.save(booking));
    }

    public AnalyticsResponse getOrganizerAnalytics(String organizerEmail) {
        User organizer = getUserByEmail(organizerEmail);
        var events = eventRepository.findByOrganizerIdOrderByEventDateAsc(organizer.getId());
        long ticketsSold = bookingRepository.countTicketsSoldByOrganizer(organizer.getId());
        BigDecimal revenue = bookingRepository.sumRevenueByOrganizer(organizer.getId());
        long totalCap = events.stream().mapToLong(Event::getTotalCapacity).sum();
        double fillRate = totalCap > 0 ? Math.round((ticketsSold * 1000.0) / totalCap) / 10.0 : 0.0;

        return AnalyticsResponse.builder()
                .totalEvents((long) events.size())
                .totalTicketsSold(ticketsSold)
                .grossRevenue(revenue)
                .averageFillRate(fillRate)
                .build();
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public BookingResponse toResponse(Booking b) {
        return BookingResponse.from(b);
    }
}
