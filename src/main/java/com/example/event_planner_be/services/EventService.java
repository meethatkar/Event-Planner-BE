package com.example.event_planner_be.services;

import com.example.event_planner_be.dto.CreateEventRequest;
import com.example.event_planner_be.dto.EventResponse;
import com.example.event_planner_be.entitires.Event;
import com.example.event_planner_be.entitires.User;
import com.example.event_planner_be.exceptions.BadRequestException;
import com.example.event_planner_be.exceptions.ResourceNotFoundException;
import com.example.event_planner_be.repositories.EventRepository;
import com.example.event_planner_be.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public Page<EventResponse> searchEvents(String keyword, String category, String city,
                                            BigDecimal minPrice, BigDecimal maxPrice,
                                            boolean onlyAvailable, Pageable pageable) {
        return eventRepository.searchEvents(
                normalizeFilter(keyword),
                normalizeFilter(category),
                normalizeFilter(city),
                minPrice,
                maxPrice,
                onlyAvailable,
                pageable
        ).map(this::toResponse);
    }

    public EventResponse getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        return toResponse(event);
    }

    public List<EventResponse> getOrganizerEvents(String organizerEmail) {
        User organizer = getUser(organizerEmail);
        return eventRepository.findByOrganizerIdOrderByEventDateAsc(organizer.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public EventResponse createEvent(String organizerEmail, CreateEventRequest req) {
        User organizer = getUser(organizerEmail);
        Event event = eventRepository.save(Event.builder()
                .organizer(organizer)
                .title(req.getTitle())
                .description(req.getDescription())
                .category(req.getCategory())
                .city(req.getCity())
                .venue(req.getVenue())
                .coverImageUrl(req.getCoverImageUrl())
                .eventDate(req.getEventDate())
                .ticketPrice(req.getTicketPrice())
                .totalCapacity(req.getTotalCapacity())
                .availableSeats(req.getTotalCapacity())
                .status(Event.Status.PUBLISHED)
                .build());
        return toResponse(event);
    }

    @Transactional
    public EventResponse updateEvent(String organizerEmail, Long eventId, CreateEventRequest req) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.getOrganizer().getEmail().equals(organizerEmail)) {
            throw new BadRequestException("You can only edit your own events");
        }
        int bookedSeats = event.getTotalCapacity() - event.getAvailableSeats();
        if (req.getTotalCapacity() < bookedSeats) {
            throw new BadRequestException("New capacity cannot be less than already booked seats (" + bookedSeats + ")");
        }
        event.setTitle(req.getTitle());
        event.setDescription(req.getDescription());
        event.setCategory(req.getCategory());
        event.setCity(req.getCity());
        event.setVenue(req.getVenue());
        event.setCoverImageUrl(req.getCoverImageUrl());
        event.setEventDate(req.getEventDate());
        event.setTicketPrice(req.getTicketPrice());
        event.setAvailableSeats(req.getTotalCapacity() - bookedSeats);
        event.setTotalCapacity(req.getTotalCapacity());
        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            try {
                event.setStatus(Event.Status.valueOf(req.getStatus().trim().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid event status: " + req.getStatus());
            }
        }
        return toResponse(eventRepository.save(event));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private String normalizeFilter(String value) {
        return value == null ? "" : value.toLowerCase().trim();
    }

    public EventResponse toResponse(Event e) {
        return EventResponse.builder()
                .id(e.getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .category(e.getCategory())
                .city(e.getCity())
                .venue(e.getVenue())
                .coverImageUrl(e.getCoverImageUrl())
                .eventDate(e.getEventDate())
                .ticketPrice(e.getTicketPrice())
                .totalCapacity(e.getTotalCapacity())
                .availableSeats(e.getAvailableSeats())
                .status(e.getStatus().name())
                .organizerName(e.getOrganizer().getFullName())
                .build();
    }
}

