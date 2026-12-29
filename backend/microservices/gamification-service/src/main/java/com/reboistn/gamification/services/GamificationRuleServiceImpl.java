/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.EntityNotFoundException
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.GamificationRule;
import com.reboistn.gamification.repositories.GamificationRuleRepository;
import com.reboistn.gamification.services.igamificationrule;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GamificationRuleServiceImpl
implements igamificationrule {
    private final GamificationRuleRepository repository;

    public GamificationRuleServiceImpl(GamificationRuleRepository repository) {
        this.repository = repository;
    }

    @Override
    public GamificationRule create(GamificationRule item) {
        item.setId(null);
        return (GamificationRule)this.repository.save(item);
    }

    @Override
    @Transactional(readOnly=true)
    public List<GamificationRule> findAll() {
        return this.repository.findAll();
    }

    @Override
    @Transactional(readOnly=true)
    public GamificationRule findById(Long id) {
        return (GamificationRule)this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException("GamificationRule introuvable avec id : " + id));
    }

    @Override
    public GamificationRule update(Long id, GamificationRule item) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("GamificationRule introuvable avec id : " + id);
        }
        item.setId(id);
        return (GamificationRule)this.repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("GamificationRule introuvable avec id : " + id);
        }
        this.repository.deleteById(id);
    }
}

