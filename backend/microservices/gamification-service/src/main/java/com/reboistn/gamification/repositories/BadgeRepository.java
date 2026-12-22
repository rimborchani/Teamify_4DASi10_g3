package com.reboistn.gamification.repositories;

import com.reboistn.gamification.entities.Badge;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BadgeRepository extends JpaRepository<Badge, Long> {
}
