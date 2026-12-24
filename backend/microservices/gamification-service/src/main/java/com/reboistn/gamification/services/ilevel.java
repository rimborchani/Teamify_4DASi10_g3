package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.Level;
import java.util.List;

public interface ilevel {
    Level create(Level item);
    List<Level> findAll();
    Level findById(Long id);
    Level update(Long id, Level item);
    void delete(Long id);
}
