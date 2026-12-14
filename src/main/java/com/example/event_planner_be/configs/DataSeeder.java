package com.example.event_planner_be.configs;


import com.example.event_planner_be.entitires.*;
import com.example.event_planner_be.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final BookingRepository bookingRepository;
    private final WaitlistRepository waitlistRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        User organizer = userRepository.save(User.builder()
                .fullName("Aarav Mehta (Organizer)")
                .email("organizer@demo.com")
                .password(passwordEncoder.encode("Demo@123"))
                .role(User.Role.ORGANIZER)
                .build());

        User attendee1 = userRepository.save(User.builder()
                .fullName("Riya Sharma")
                .email("attendee1@demo.com")
                .password(passwordEncoder.encode("Demo@123"))
                .role(User.Role.ATTENDEE)
                .build());

        User attendee2 = userRepository.save(User.builder()
                .fullName("Kabir Verma")
                .email("attendee2@demo.com")
                .password(passwordEncoder.encode("Demo@123"))
                .role(User.Role.ATTENDEE)
                .build());

        // Event 1: Sold-out event with active waitlist for instant auto-promotion demo
        Event soldOutEvent = eventRepository.save(Event.builder()
                .organizer(organizer)
                .title("Mumbai AI & Cloud Summit 2026")
                .description("Hands-on engineering talks on distributed systems and Spring Boot.")
                .category("Tech")
                .city("Mumbai")
                .venue("Jio World Convention Centre, BKC")
                .coverImageUrl("https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800")
                .eventDate(LocalDateTime.now().plusDays(10))
                .ticketPrice(new BigDecimal("999.00"))
                .totalCapacity(2)
                .availableSeats(0)
                .status(Event.Status.PUBLISHED)
                .build());

        bookingRepository.save(Booking.builder()
                .confirmationCode("EVT-2026-DEMO1")
                .user(attendee1)
                .event(soldOutEvent)
                .quantity(2)
                .unitPrice(new BigDecimal("999.00"))
                .discountAmount(BigDecimal.ZERO)
                .finalPrice(new BigDecimal("1998.00"))
                .status(Booking.Status.CONFIRMED)
                .build());

        waitlistRepository.save(WaitlistEntry.builder()
                .user(attendee2)
                .event(soldOutEvent)
                .requestedQuantity(1)
                .status(WaitlistEntry.Status.WAITING)
                .build());

        // 5 Available Events across categories
        List<Event> openEvents = eventRepository.saveAll(List.of(
                Event.builder().organizer(organizer).title("Indie Sunset Acoustic Night")
                        .description("Live unplugged performances by Mumbai indie artists.")
                        .category("Music").city("Mumbai").venue("antiSOCIAL, Lower Parel")
                        .coverImageUrl("https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?w=800")
                        .eventDate(LocalDateTime.now().plusDays(5)).ticketPrice(new BigDecimal("499.00"))
                        .totalCapacity(50).availableSeats(14).status(Event.Status.PUBLISHED).build(),
                Event.builder().organizer(organizer).title("System Design & Concurrency Workshop")
                        .description("Deep dive into optimistic locking, queues, and PostgreSQL indexing.")
                        .category("Workshop").city("Bengaluru").venue("WeWork Residency Road")
                        .coverImageUrl("https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=800")
                        .eventDate(LocalDateTime.now().plusDays(7)).ticketPrice(new BigDecimal("799.00"))
                        .totalCapacity(30).availableSeats(4).status(Event.Status.PUBLISHED).build(),
                Event.builder().organizer(organizer).title("Startup Founders & Angels Mixer")
                        .description("Pitch feedback and networking with early-stage founders.")
                        .category("Business").city("Delhi").venue("CyberHub Amphitheatre")
                        .coverImageUrl("https://images.unsplash.com/photo-1515187029135-18ee286d815b?w=800")
                        .eventDate(LocalDateTime.now().plusDays(12)).ticketPrice(new BigDecimal("1200.00"))
                        .totalCapacity(80).availableSeats(45).status(Event.Status.PUBLISHED).build(),
                Event.builder().organizer(organizer).title("Midnight Turf Football Championship")
                        .description("5v5 knockout tournament under floodlights.")
                        .category("Sports").city("Mumbai").venue("Kickoff Arena, Andheri")
                        .coverImageUrl("https://images.unsplash.com/photo-1579952363873-27f3bade9f55?w=800")
                        .eventDate(LocalDateTime.now().plusDays(3)).ticketPrice(new BigDecimal("350.00"))
                        .totalCapacity(40).availableSeats(18).status(Event.Status.PUBLISHED).build(),
                Event.builder().organizer(organizer).title("Open Source Community Meetup")
                        .description("Free community meetup for contributors and maintainers.")
                        .category("Tech").city("Pune").venue("Balewadi High Street")
                        .coverImageUrl("https://images.unsplash.com/photo-1505373877841-8d25f7d46678?w=800")
                        .eventDate(LocalDateTime.now().plusDays(15)).ticketPrice(BigDecimal.ZERO)
                        .totalCapacity(100).availableSeats(62).status(Event.Status.PUBLISHED).build()
        ));

        promoCodeRepository.saveAll(List.of(
                PromoCode.builder().code("WELCOME20").discountType(PromoCode.DiscountType.PERCENTAGE)
                        .discountValue(new BigDecimal("20.00")).minQuantity(1).maxUses(100)
                        .expiresAt(LocalDateTime.now().plusMonths(2)).active(true).event(null).build(),
                PromoCode.builder().code("FLAT100").discountType(PromoCode.DiscountType.FIXED_AMOUNT)
                        .discountValue(new BigDecimal("100.00")).minQuantity(1).maxUses(50)
                        .expiresAt(LocalDateTime.now().plusMonths(2)).active(true).event(openEvents.get(0)).build()
        ));
    }
}
