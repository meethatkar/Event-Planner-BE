package com.example.event_planner_be.controllers;

import com.example.event_planner_be.dto.WaitlistRequest;
import com.example.event_planner_be.dto.WaitlistResponse;
import com.example.event_planner_be.services.WaitlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class WaitlistController {

    private final WaitlistService waitlistService;

    @PostMapping("/events/{id}/waitlist")
    public ResponseEntity<WaitlistResponse> joinWaitlist(
            @PathVariable Long id,
            @Valid @RequestBody WaitlistRequest request,
            Authentication authentication
    ) {
        WaitlistResponse response = waitlistService.joinWaitlist(authentication.getName(), id, request.getRequestedQuantity());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/waitlist/me")
    public ResponseEntity<List<WaitlistResponse>> getMyWaitlists(Authentication authentication) {
        return ResponseEntity.ok(waitlistService.getUserWaitlists(authentication.getName()));
    }

    @DeleteMapping("/waitlist/{id}")
    public ResponseEntity<Void> leaveWaitlist(
            @PathVariable Long id,
            Authentication authentication
    ) {
        waitlistService.leaveWaitlist(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}