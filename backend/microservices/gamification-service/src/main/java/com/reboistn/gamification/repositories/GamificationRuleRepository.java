package com.reboistn.gamification.repositories;

import com.reboistn.gamification.entities.GamificationRule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GamificationRuleRepository extends JpaRepository<GamificationRule, Long> {
}
