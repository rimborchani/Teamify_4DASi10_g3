package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.Badge;
import java.util.List;

public interface ibadge {
    Badge create(Badge item);
    List<Badge> findAll();
    Badge findById(Long id);
    Badge update(Long id, Badge item);
    void delete(Long id);
}
