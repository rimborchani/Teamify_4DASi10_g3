package com.reboistn.gamification.repositories;

import com.reboistn.gamification.entities.PointTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointTransactionRepository extends JpaRepository<PointTransaction, Long> {
}
