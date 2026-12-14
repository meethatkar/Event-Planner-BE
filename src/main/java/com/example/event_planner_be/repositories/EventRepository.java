package com.example.event_planner_be.repositories;

import com.example.event_planner_be.entitires.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByOrganizerIdOrderByEventDateAsc(Long organizerId);

    @Query("""
        SELECT e FROM Event e
        WHERE e.status = 'PUBLISHED'
          AND (:keyword = '' OR LOWER(e.title) LIKE CONCAT('%', :keyword, '%')
               OR LOWER(e.description) LIKE CONCAT('%', :keyword, '%'))
          AND (:category = '' OR LOWER(e.category) = :category)
          AND (:city = '' OR LOWER(e.city) = :city)
          AND (:minPrice IS NULL OR e.ticketPrice >= :minPrice)
          AND (:maxPrice IS NULL OR e.ticketPrice <= :maxPrice)
          AND (:onlyAvailable = false OR e.availableSeats > 0)
    """)
    Page<Event> searchEvents(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("city") String city,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("onlyAvailable") boolean onlyAvailable,
            Pageable pageable
    );
}
