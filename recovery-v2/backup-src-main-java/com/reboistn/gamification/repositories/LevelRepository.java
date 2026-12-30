package com.reboistn.gamification.repositories;

import com.reboistn.gamification.entities.Level;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LevelRepository extends JpaRepository<Level, Long> {
}
