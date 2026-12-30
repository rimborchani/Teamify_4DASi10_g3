/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.EntityNotFoundException
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.dto.PointsEvent;
import com.reboistn.gamification.entities.PointTransaction;
import com.reboistn.gamification.repositories.PointTransactionRepository;
import com.reboistn.gamification.services.PointsProducer;
import com.reboistn.gamification.services.ipointtransaction;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PointTransactionServiceImpl
implements ipointtransaction {
    private final PointTransactionRepository repository;
    private final PointsProducer pointsProducer;

    public PointTransactionServiceImpl(PointTransactionRepository repository, PointsProducer pointsProducer) {
        this.repository = repository;
        this.pointsProducer = pointsProducer;
    }

    @Override
    public PointTransaction create(PointTransaction item) {
        item.setId(null);
        PointTransaction saved = (PointTransaction)this.repository.save(item);
        PointsEvent event = new PointsEvent(saved.getId(), saved.getStudentId(), saved.getPoints(), saved.getMotif());
        this.pointsProducer.envoyerPoints(event);
        return saved;
    }

    @Override
    @Transactional(readOnly=true)
    public List<PointTransaction> findAll() {
        return this.repository.findAll();
    }

    @Override
    @Transactional(readOnly=true)
    public PointTransaction findById(Long id) {
        return (PointTransaction)this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException("PointTransaction introuvable avec id : " + id));
    }

    @Override
    public PointTransaction update(Long id, PointTransaction item) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("PointTransaction introuvable avec id : " + id);
        }
        item.setId(id);
        return (PointTransaction)this.repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("PointTransaction introuvable avec id : " + id);
        }
        this.repository.deleteById(id);
    }
}

