package com.reboistn.gamification.repositories;

import com.reboistn.gamification.entities.StudentBadge;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentBadgeRepository extends JpaRepository<StudentBadge, Long> {
}
