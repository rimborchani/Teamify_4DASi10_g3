package com.reboistn.gamification.repositories;

import com.reboistn.gamification.entities.TeamPointTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamPointTransactionRepository extends JpaRepository<TeamPointTransaction, Long> {
}
