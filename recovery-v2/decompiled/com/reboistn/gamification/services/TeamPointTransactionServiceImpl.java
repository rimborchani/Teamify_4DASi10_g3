/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.EntityNotFoundException
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.TeamPointTransaction;
import com.reboistn.gamification.repositories.TeamPointTransactionRepository;
import com.reboistn.gamification.services.iteampointtransaction;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TeamPointTransactionServiceImpl
implements iteampointtransaction {
    private final TeamPointTransactionRepository repository;

    public TeamPointTransactionServiceImpl(TeamPointTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public TeamPointTransaction create(TeamPointTransaction item) {
        item.setId(null);
        return (TeamPointTransaction)this.repository.save(item);
    }

    @Override
    @Transactional(readOnly=true)
    public List<TeamPointTransaction> findAll() {
        return this.repository.findAll();
    }

    @Override
    @Transactional(readOnly=true)
    public TeamPointTransaction findById(Long id) {
        return (TeamPointTransaction)this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException("TeamPointTransaction introuvable avec id : " + id));
    }

    @Override
    public TeamPointTransaction update(Long id, TeamPointTransaction item) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("TeamPointTransaction introuvable avec id : " + id);
        }
        item.setId(id);
        return (TeamPointTransaction)this.repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("TeamPointTransaction introuvable avec id : " + id);
        }
        this.repository.deleteById(id);
    }
}

