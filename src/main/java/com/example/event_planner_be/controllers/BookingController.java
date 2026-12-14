package com.example.event_planner_be.controllers;

import com.example.event_planner_be.dto.BookingRequest;
import com.example.event_planner_be.dto.BookingResponse;
import com.example.event_planner_be.dto.PricePreviewRequest;
import com.example.event_planner_be.dto.PricePreviewResponse;
import com.example.event_planner_be.services.BookingService;
import com.example.event_planner_be.services.PricingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final PricingService pricingService;

    @PostMapping("/preview-price")
    public ResponseEntity<PricePreviewResponse> previewPrice(@Valid @RequestBody PricePreviewRequest request) {
        return ResponseEntity.ok(pricingService.previewPrice(request));
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication
    ) {
        BookingResponse response = bookingService.createBooking(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<List<BookingResponse>> getMyBookings(Authentication authentication) {
        return ResponseEntity.ok(bookingService.getUserBookings(authentication.getName()));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(bookingService.cancelBooking(authentication.getName(), id));
    }
}