package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.StudentBadge;
import com.reboistn.gamification.repositories.StudentBadgeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

@Service
@Transactional
public class StudentBadgeServiceImpl implements istudentbadge {
    private final StudentBadgeRepository repository;

    public StudentBadgeServiceImpl(StudentBadgeRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudentBadge create(StudentBadge item) {
        item.setId(null);
        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentBadge> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentBadge findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(
                "StudentBadge introuvable avec id : " + id));
    }

    @Override
    public StudentBadge update(Long id, StudentBadge item) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("StudentBadge introuvable avec id : " + id);
        }
        item.setId(id);
        return repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("StudentBadge introuvable avec id : " + id);
        }
        repository.deleteById(id);
    }
}
