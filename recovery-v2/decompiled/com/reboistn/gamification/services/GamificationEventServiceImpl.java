/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.EntityNotFoundException
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.GamificationEvent;
import com.reboistn.gamification.repositories.GamificationEventRepository;
import com.reboistn.gamification.services.igamificationevent;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GamificationEventServiceImpl
implements igamificationevent {
    private final GamificationEventRepository repository;

    public GamificationEventServiceImpl(GamificationEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public GamificationEvent create(GamificationEvent item) {
        item.setId(null);
        return (GamificationEvent)this.repository.save(item);
    }

    @Override
    @Transactional(readOnly=true)
    public List<GamificationEvent> findAll() {
        return this.repository.findAll();
    }

    @Override
    @Transactional(readOnly=true)
    public GamificationEvent findById(Long id) {
        return (GamificationEvent)this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException("GamificationEvent introuvable avec id : " + id));
    }

    @Override
    public GamificationEvent update(Long id, GamificationEvent item) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("GamificationEvent introuvable avec id : " + id);
        }
        item.setId(id);
        return (GamificationEvent)this.repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("GamificationEvent introuvable avec id : " + id);
        }
        this.repository.deleteById(id);
    }
}

