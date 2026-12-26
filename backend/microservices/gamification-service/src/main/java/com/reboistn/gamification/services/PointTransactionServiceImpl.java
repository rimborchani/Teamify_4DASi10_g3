package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.PointTransaction;
import com.reboistn.gamification.repositories.PointTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

@Service
@Transactional
public class PointTransactionServiceImpl implements ipointtransaction {
    private final PointTransactionRepository repository;

    public PointTransactionServiceImpl(PointTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public PointTransaction create(PointTransaction item) {
        item.setId(null);
        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PointTransaction> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PointTransaction findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(
                "PointTransaction introuvable avec id : " + id));
    }

    @Override
    public PointTransaction update(Long id, PointTransaction item) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("PointTransaction introuvable avec id : " + id);
        }
        item.setId(id);
        return repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("PointTransaction introuvable avec id : " + id);
        }
        repository.deleteById(id);
    }
}
