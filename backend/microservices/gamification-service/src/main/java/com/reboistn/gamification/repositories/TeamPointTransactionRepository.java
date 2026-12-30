/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.reboistn.gamification.repositories;

import com.reboistn.gamification.entities.TeamPointTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamPointTransactionRepository
extends JpaRepository<TeamPointTransaction, Long> {
}

