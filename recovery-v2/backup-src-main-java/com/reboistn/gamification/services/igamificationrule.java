package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.GamificationRule;
import java.util.List;

public interface igamificationrule {
    GamificationRule create(GamificationRule item);
    List<GamificationRule> findAll();
    GamificationRule findById(Long id);
    GamificationRule update(Long id, GamificationRule item);
    void delete(Long id);
}
