/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.EntityNotFoundException
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.Badge;
import com.reboistn.gamification.repositories.BadgeRepository;
import com.reboistn.gamification.services.ibadge;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BadgeServiceImpl
implements ibadge {
    private final BadgeRepository repository;

    public BadgeServiceImpl(BadgeRepository repository) {
        this.repository = repository;
    }

    @Override
    public Badge create(Badge item) {
        item.setId(null);
        return (Badge)this.repository.save(item);
    }

    @Override
    @Transactional(readOnly=true)
    public List<Badge> findAll() {
        return this.repository.findAll();
    }

    @Override
    @Transactional(readOnly=true)
    public Badge findById(Long id) {
        return (Badge)this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Badge introuvable avec id : " + id));
    }

    @Override
    public Badge update(Long id, Badge item) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("Badge introuvable avec id : " + id);
        }
        item.setId(id);
        return (Badge)this.repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("Badge introuvable avec id : " + id);
        }
        this.repository.deleteById(id);
    }
}

