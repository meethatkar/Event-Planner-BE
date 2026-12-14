package com.example.event_planner_be.controllers;

import com.example.event_planner_be.dto.*;
import com.example.event_planner_be.services.BookingService;
import com.example.event_planner_be.services.EventService;
import com.example.event_planner_be.services.PricingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizer")
@PreAuthorize("hasRole('ORGANIZER')")
@RequiredArgsConstructor
public class OrganizerController {

    private final EventService eventService;
    private final PricingService pricingService;
    private final BookingService bookingService;

    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getMyEvents(Authentication authentication) {
        return ResponseEntity.ok(eventService.getOrganizerEvents(authentication.getName()));
    }

    @PostMapping("/events")
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody CreateEventRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(authentication.getName(), request));
    }

    @PutMapping("/events/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody CreateEventRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(eventService.updateEvent(authentication.getName(), id, request));
    }

    @PostMapping("/events/{id}/promos")
    public ResponseEntity<PromoResponse> createPromo(
            @PathVariable Long id,
            @Valid @RequestBody CreatePromoRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pricingService.createPromoCode(authentication.getName(), id, request));
    }

    @GetMapping("/events/{id}/promos")
    public ResponseEntity<List<PromoResponse>> getEventPromos(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(pricingService.getOrganizerPromos(authentication.getName(), id));
    }

    @GetMapping("/events/{id}/roster")
    public ResponseEntity<RosterResponse> getEventRoster(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(bookingService.getEventRoster(authentication.getName(), id));
    }

    @PatchMapping("/events/{eventId}/roster/{bookingId}/checkin")
    public ResponseEntity<BookingResponse> toggleCheckIn(
            @PathVariable Long eventId,
            @PathVariable Long bookingId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(bookingService.toggleCheckIn(authentication.getName(), eventId, bookingId));
    }

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics(Authentication authentication) {
        return ResponseEntity.ok(bookingService.getOrganizerAnalytics(authentication.getName()));
    }
}