package com.reboistn.gamification.repositories;

import com.reboistn.gamification.entities.GamificationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GamificationEventRepository extends JpaRepository<GamificationEvent, Long> {
}
