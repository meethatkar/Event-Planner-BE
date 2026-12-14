package com.example.event_planner_be.repositories;

import com.example.event_planner_be.entitires.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long> {
    // FIFO queue ordering for auto-promotion
    List<WaitlistEntry> findByEventIdAndStatusOrderByCreatedAtAsc(Long eventId, WaitlistEntry.Status status);
    List<WaitlistEntry> findByUserIdOrderByCreatedAtDesc(Long userId);
    boolean existsByUserIdAndEventIdAndStatus(Long userId, Long eventId, WaitlistEntry.Status status);
    long countByEventIdAndStatus(Long eventId, WaitlistEntry.Status status);
}
