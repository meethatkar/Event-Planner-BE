package com.example.event_planner_be.configs;

import com.example.event_planner_be.entitires.*;
import com.example.event_planner_be.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        User organizer = userRepository.save(User.builder()
                .fullName("Aarav Mehta (Organizer)")
                .email("organizer@demo.com")
                .password(passwordEncoder.encode("Demo@123"))
                .role(User.Role.ORGANIZER)
                .build());

        User attendee = userRepository.save(User.builder()
                .fullName("Ananya Patel")
                .email("attendee@demo.com")
                .password(passwordEncoder.encode("Demo@123"))
                .role(User.Role.ATTENDEE)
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

        // 5 Available Events across categories (availableSeats = totalCapacity - confirmed bookings)
        Event musicEvent = eventRepository.save(Event.builder()
                .organizer(organizer)
                .title("Indie Sunset Acoustic Night")
                .description("Live unplugged performances by Mumbai indie artists.")
                .category("Music")
                .city("Mumbai")
                .venue("antiSOCIAL, Lower Parel")
                .coverImageUrl("https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?w=800")
                .eventDate(LocalDateTime.now().plusDays(5))
                .ticketPrice(new BigDecimal("499.00"))
                .totalCapacity(50)
                .availableSeats(44)
                .status(Event.Status.PUBLISHED)
                .build());

        Event workshopEvent = eventRepository.save(Event.builder()
                .organizer(organizer)
                .title("System Design & Concurrency Workshop")
                .description("Deep dive into optimistic locking, queues, and PostgreSQL indexing.")
                .category("Workshop")
                .city("Bengaluru")
                .venue("WeWork Residency Road")
                .coverImageUrl("https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=800")
                .eventDate(LocalDateTime.now().plusDays(7))
                .ticketPrice(new BigDecimal("799.00"))
                .totalCapacity(30)
                .availableSeats(26)
                .status(Event.Status.PUBLISHED)
                .build());

        Event businessEvent = eventRepository.save(Event.builder()
                .organizer(organizer)
                .title("Startup Founders & Angels Mixer")
                .description("Pitch feedback and networking with early-stage founders.")
                .category("Business")
                .city("Delhi")
                .venue("CyberHub Amphitheatre")
                .coverImageUrl("https://images.unsplash.com/photo-1515187029135-18ee286d815b?w=800")
                .eventDate(LocalDateTime.now().plusDays(12))
                .ticketPrice(new BigDecimal("1200.00"))
                .totalCapacity(80)
                .availableSeats(77)
                .status(Event.Status.PUBLISHED)
                .build());

        Event sportsEvent = eventRepository.save(Event.builder()
                .organizer(organizer)
                .title("Midnight Turf Football Championship")
                .description("5v5 knockout tournament under floodlights.")
                .category("Sports")
                .city("Mumbai")
                .venue("Kickoff Arena, Andheri")
                .coverImageUrl("https://images.unsplash.com/photo-1579952363873-27f3bade9f55?w=800")
                .eventDate(LocalDateTime.now().plusDays(3))
                .ticketPrice(new BigDecimal("350.00"))
                .totalCapacity(40)
                .availableSeats(38)
                .status(Event.Status.PUBLISHED)
                .build());

        Event freeEvent = eventRepository.save(Event.builder()
                .organizer(organizer)
                .title("Open Source Community Meetup")
                .description("Free community meetup for contributors and maintainers.")
                .category("Tech")
                .city("Pune")
                .venue("Balewadi High Street")
                .coverImageUrl("https://images.unsplash.com/photo-1505373877841-8d25f7d46678?w=800")
                .eventDate(LocalDateTime.now().plusDays(15))
                .ticketPrice(BigDecimal.ZERO)
                .totalCapacity(100)
                .availableSeats(97)
                .status(Event.Status.PUBLISHED)
                .build());

        // Promo codes
        promoCodeRepository.saveAll(List.of(
                PromoCode.builder()
                        .code("WELCOME20")
                        .discountType(PromoCode.DiscountType.PERCENTAGE)
                        .discountValue(new BigDecimal("20.00"))
                        .minQuantity(1)
                        .maxUses(100)
                        .currentUses(1)
                        .expiresAt(LocalDateTime.now().plusMonths(2))
                        .active(true)
                        .event(null)
                        .build(),
                PromoCode.builder()
                        .code("FLAT100")
                        .discountType(PromoCode.DiscountType.FIXED_AMOUNT)
                        .discountValue(new BigDecimal("100.00"))
                        .minQuantity(1)
                        .maxUses(50)
                        .currentUses(1)
                        .expiresAt(LocalDateTime.now().plusMonths(2))
                        .active(true)
                        .event(musicEvent)
                        .build(),
                PromoCode.builder()
                        .code("TECH50")
                        .discountType(PromoCode.DiscountType.FIXED_AMOUNT)
                        .discountValue(new BigDecimal("50.00"))
                        .minQuantity(2)
                        .maxUses(25)
                        .currentUses(0)
                        .expiresAt(LocalDateTime.now().plusMonths(2))
                        .active(true)
                        .event(workshopEvent)
                        .build()
        ));

        // Seeded Bookings (confirmed, promo-applied, checked-in, waitlist-promoted, and cancelled)
        bookingRepository.saveAll(List.of(
                Booking.builder()
                        .confirmationCode("EVT-2026-DEMO1")
                        .user(attendee1)
                        .event(soldOutEvent)
                        .quantity(2)
                        .unitPrice(new BigDecimal("999.00"))
                        .discountAmount(BigDecimal.ZERO)
                        .finalPrice(new BigDecimal("1998.00"))
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(false)
                        .promotedFromWaitlist(false)
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-MUS01")
                        .user(attendee)
                        .event(musicEvent)
                        .quantity(2)
                        .unitPrice(new BigDecimal("499.00"))
                        .discountAmount(new BigDecimal("100.00"))
                        .finalPrice(new BigDecimal("898.00"))
                        .promoCodeUsed("FLAT100")
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(true)
                        .promotedFromWaitlist(false)
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-MUS02")
                        .user(attendee2)
                        .event(musicEvent)
                        .quantity(4)
                        .unitPrice(new BigDecimal("499.00"))
                        .discountAmount(BigDecimal.ZERO)
                        .finalPrice(new BigDecimal("1996.00"))
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(false)
                        .promotedFromWaitlist(false)
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-WRK01")
                        .user(attendee)
                        .event(workshopEvent)
                        .quantity(1)
                        .unitPrice(new BigDecimal("799.00"))
                        .discountAmount(new BigDecimal("159.80"))
                        .finalPrice(new BigDecimal("639.20"))
                        .promoCodeUsed("WELCOME20")
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(false)
                        .promotedFromWaitlist(false)
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-WRK02")
                        .user(attendee1)
                        .event(workshopEvent)
                        .quantity(3)
                        .unitPrice(new BigDecimal("799.00"))
                        .discountAmount(BigDecimal.ZERO)
                        .finalPrice(new BigDecimal("2397.00"))
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(true)
                        .promotedFromWaitlist(false)
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-BUS01")
                        .user(attendee)
                        .event(businessEvent)
                        .quantity(2)
                        .unitPrice(new BigDecimal("1200.00"))
                        .discountAmount(BigDecimal.ZERO)
                        .finalPrice(new BigDecimal("2400.00"))
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(false)
                        .promotedFromWaitlist(false)
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-BUS02")
                        .user(attendee2)
                        .event(businessEvent)
                        .quantity(1)
                        .unitPrice(new BigDecimal("1200.00"))
                        .discountAmount(BigDecimal.ZERO)
                        .finalPrice(new BigDecimal("1200.00"))
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(false)
                        .promotedFromWaitlist(true)
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-SPT01")
                        .user(attendee1)
                        .event(sportsEvent)
                        .quantity(2)
                        .unitPrice(new BigDecimal("350.00"))
                        .discountAmount(BigDecimal.ZERO)
                        .finalPrice(new BigDecimal("700.00"))
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(false)
                        .promotedFromWaitlist(false)
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-SPT02")
                        .user(attendee)
                        .event(sportsEvent)
                        .quantity(2)
                        .unitPrice(new BigDecimal("350.00"))
                        .discountAmount(BigDecimal.ZERO)
                        .finalPrice(new BigDecimal("700.00"))
                        .status(Booking.Status.CANCELLED)
                        .checkedIn(false)
                        .promotedFromWaitlist(false)
                        .cancelledAt(LocalDateTime.now().minusDays(1))
                        .build(),
                Booking.builder()
                        .confirmationCode("EVT-2026-OSS01")
                        .user(attendee)
                        .event(freeEvent)
                        .quantity(3)
                        .unitPrice(BigDecimal.ZERO)
                        .discountAmount(BigDecimal.ZERO)
                        .finalPrice(BigDecimal.ZERO)
                        .status(Booking.Status.CONFIRMED)
                        .checkedIn(false)
                        .promotedFromWaitlist(false)
                        .build()
        ));

        // Seeded Waitlist entries on the sold-out event
        waitlistRepository.saveAll(List.of(
                WaitlistEntry.builder()
                        .user(attendee)
                        .event(soldOutEvent)
                        .requestedQuantity(1)
                        .status(WaitlistEntry.Status.WAITING)
                        .build(),
                WaitlistEntry.builder()
                        .user(attendee2)
                        .event(soldOutEvent)
                        .requestedQuantity(1)
                        .status(WaitlistEntry.Status.WAITING)
                        .build()
        ));

        // Seeded Notifications
        notificationRepository.saveAll(List.of(
                Notification.builder()
                        .user(attendee)
                        .eventId(musicEvent.getId())
                        .title("Booking Confirmed")
                        .message("Booking EVT-2026-MUS01 for Indie Sunset Acoustic Night is confirmed.")
                        .isRead(false)
                        .build(),
                Notification.builder()
                        .user(attendee)
                        .eventId(workshopEvent.getId())
                        .title("Booking Confirmed")
                        .message("Booking EVT-2026-WRK01 for System Design & Concurrency Workshop is confirmed.")
                        .isRead(false)
                        .build(),
                Notification.builder()
                        .user(attendee)
                        .eventId(businessEvent.getId())
                        .title("Booking Confirmed")
                        .message("Booking EVT-2026-BUS01 for Startup Founders & Angels Mixer is confirmed.")
                        .isRead(true)
                        .build(),
                Notification.builder()
                        .user(attendee1)
                        .eventId(soldOutEvent.getId())
                        .title("Booking Confirmed")
                        .message("Booking EVT-2026-DEMO1 for Mumbai AI & Cloud Summit 2026 is confirmed.")
                        .isRead(false)
                        .build(),
                Notification.builder()
                        .user(attendee2)
                        .eventId(businessEvent.getId())
                        .title("Promoted from Waitlist!")
                        .message("A spot opened for Startup Founders & Angels Mixer. Code: EVT-2026-BUS02")
                        .isRead(false)
                        .build()
        ));
    }
}
