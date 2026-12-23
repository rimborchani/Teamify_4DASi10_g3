package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.Badge;
import com.reboistn.gamification.repositories.BadgeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

@Service
@Transactional
public class BadgeServiceImpl implements ibadge {
    private final BadgeRepository repository;

    public BadgeServiceImpl(BadgeRepository repository) {
        this.repository = repository;
    }

    @Override
    public Badge create(Badge item) {
        item.setId(null);
        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Badge> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Badge findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(
                "Badge introuvable avec id : " + id));
    }

    @Override
    public Badge update(Long id, Badge item) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Badge introuvable avec id : " + id);
        }
        item.setId(id);
        return repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Badge introuvable avec id : " + id);
        }
        repository.deleteById(id);
    }
}
