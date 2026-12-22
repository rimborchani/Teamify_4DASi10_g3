package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.GamificationEvent;
import com.reboistn.gamification.repositories.GamificationEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

@Service
@Transactional
public class GamificationEventServiceImpl implements igamificationevent {
    private final GamificationEventRepository repository;

    public GamificationEventServiceImpl(GamificationEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public GamificationEvent create(GamificationEvent item) {
        item.setId(null);
        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GamificationEvent> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public GamificationEvent findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(
                "GamificationEvent introuvable avec id : " + id));
    }

    @Override
    public GamificationEvent update(Long id, GamificationEvent item) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("GamificationEvent introuvable avec id : " + id);
        }
        item.setId(id);
        return repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("GamificationEvent introuvable avec id : " + id);
        }
        repository.deleteById(id);
    }
}
