/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.EntityNotFoundException
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.Level;
import com.reboistn.gamification.repositories.LevelRepository;
import com.reboistn.gamification.services.ilevel;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LevelServiceImpl
implements ilevel {
    private final LevelRepository repository;

    public LevelServiceImpl(LevelRepository repository) {
        this.repository = repository;
    }

    @Override
    public Level create(Level item) {
        item.setId(null);
        return (Level)this.repository.save(item);
    }

    @Override
    @Transactional(readOnly=true)
    public List<Level> findAll() {
        return this.repository.findAll();
    }

    @Override
    @Transactional(readOnly=true)
    public Level findById(Long id) {
        return (Level)this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Level introuvable avec id : " + id));
    }

    @Override
    public Level update(Long id, Level item) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("Level introuvable avec id : " + id);
        }
        item.setId(id);
        return (Level)this.repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("Level introuvable avec id : " + id);
        }
        this.repository.deleteById(id);
    }
}

