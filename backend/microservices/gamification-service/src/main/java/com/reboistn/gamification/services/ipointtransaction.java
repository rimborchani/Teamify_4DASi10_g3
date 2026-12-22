package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.PointTransaction;
import java.util.List;

public interface ipointtransaction {
    PointTransaction create(PointTransaction item);
    List<PointTransaction> findAll();
    PointTransaction findById(Long id);
    PointTransaction update(Long id, PointTransaction item);
    void delete(Long id);
}
