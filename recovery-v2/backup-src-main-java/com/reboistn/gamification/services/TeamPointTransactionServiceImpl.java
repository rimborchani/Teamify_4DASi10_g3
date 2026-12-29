package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.TeamPointTransaction;
import com.reboistn.gamification.repositories.TeamPointTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

@Service
@Transactional
public class TeamPointTransactionServiceImpl implements iteampointtransaction {
    private final TeamPointTransactionRepository repository;

    public TeamPointTransactionServiceImpl(TeamPointTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public TeamPointTransaction create(TeamPointTransaction item) {
        item.setId(null);
        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamPointTransaction> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public TeamPointTransaction findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(
                "TeamPointTransaction introuvable avec id : " + id));
    }

    @Override
    public TeamPointTransaction update(Long id, TeamPointTransaction item) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("TeamPointTransaction introuvable avec id : " + id);
        }
        item.setId(id);
        return repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("TeamPointTransaction introuvable avec id : " + id);
        }
        repository.deleteById(id);
    }
}
