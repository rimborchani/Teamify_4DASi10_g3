package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.Level;
import com.reboistn.gamification.repositories.LevelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

@Service
@Transactional
public class LevelServiceImpl implements ilevel {
    private final LevelRepository repository;

    public LevelServiceImpl(LevelRepository repository) {
        this.repository = repository;
    }

    @Override
    public Level create(Level item) {
        item.setId(null);
        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Level> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Level findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(
                "Level introuvable avec id : " + id));
    }

    @Override
    public Level update(Long id, Level item) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Level introuvable avec id : " + id);
        }
        item.setId(id);
        return repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Level introuvable avec id : " + id);
        }
        repository.deleteById(id);
    }
}
