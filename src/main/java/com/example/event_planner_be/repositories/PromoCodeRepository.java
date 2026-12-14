package com.example.event_planner_be.repositories;

import com.example.event_planner_be.entitires.PromoCode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PromoCodeRepository extends JpaRepository<PromoCode, Long> {
    Optional<PromoCode> findByCodeIgnoreCase(String code);
    List<PromoCode> findByEventOrganizerId(Long organizerId);
}
