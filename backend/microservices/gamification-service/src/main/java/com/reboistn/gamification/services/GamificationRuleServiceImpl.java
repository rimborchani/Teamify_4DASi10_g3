package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.GamificationRule;
import com.reboistn.gamification.repositories.GamificationRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

@Service
@Transactional
public class GamificationRuleServiceImpl implements igamificationrule {
    private final GamificationRuleRepository repository;

    public GamificationRuleServiceImpl(GamificationRuleRepository repository) {
        this.repository = repository;
    }

    @Override
    public GamificationRule create(GamificationRule item) {
        item.setId(null);
        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GamificationRule> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public GamificationRule findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(
                "GamificationRule introuvable avec id : " + id));
    }

    @Override
    public GamificationRule update(Long id, GamificationRule item) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("GamificationRule introuvable avec id : " + id);
        }
        item.setId(id);
        return repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("GamificationRule introuvable avec id : " + id);
        }
        repository.deleteById(id);
    }
}
