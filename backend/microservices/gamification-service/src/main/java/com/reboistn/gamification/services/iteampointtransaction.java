package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.TeamPointTransaction;
import java.util.List;

public interface iteampointtransaction {
    TeamPointTransaction create(TeamPointTransaction item);
    List<TeamPointTransaction> findAll();
    TeamPointTransaction findById(Long id);
    TeamPointTransaction update(Long id, TeamPointTransaction item);
    void delete(Long id);
}
