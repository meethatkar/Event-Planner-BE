package com.example.event_planner_be.repositories;

import com.example.event_planner_be.entitires.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Booking> findByEventIdOrderByCreatedAtDesc(Long eventId);

    @Query("SELECT COALESCE(SUM(b.quantity), 0) FROM Booking b WHERE b.event.organizer.id = :organizerId AND b.status = 'CONFIRMED'")
    Long countTicketsSoldByOrganizer(@Param("organizerId") Long organizerId);

    @Query("SELECT COALESCE(SUM(b.finalPrice), 0) FROM Booking b WHERE b.event.organizer.id = :organizerId AND b.status = 'CONFIRMED'")
    BigDecimal sumRevenueByOrganizer(@Param("organizerId") Long organizerId);
}
