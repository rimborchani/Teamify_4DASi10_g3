package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.GamificationEvent;
import java.util.List;

public interface igamificationevent {
    GamificationEvent create(GamificationEvent item);
    List<GamificationEvent> findAll();
    GamificationEvent findById(Long id);
    GamificationEvent update(Long id, GamificationEvent item);
    void delete(Long id);
}
