/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.EntityNotFoundException
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.StudentBadge;
import com.reboistn.gamification.repositories.StudentBadgeRepository;
import com.reboistn.gamification.services.istudentbadge;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentBadgeServiceImpl
implements istudentbadge {
    private final StudentBadgeRepository repository;

    public StudentBadgeServiceImpl(StudentBadgeRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudentBadge create(StudentBadge item) {
        item.setId(null);
        return (StudentBadge)this.repository.save(item);
    }

    @Override
    @Transactional(readOnly=true)
    public List<StudentBadge> findAll() {
        return this.repository.findAll();
    }

    @Override
    @Transactional(readOnly=true)
    public StudentBadge findById(Long id) {
        return (StudentBadge)this.repository.findById(id).orElseThrow(() -> new EntityNotFoundException("StudentBadge introuvable avec id : " + id));
    }

    @Override
    public StudentBadge update(Long id, StudentBadge item) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("StudentBadge introuvable avec id : " + id);
        }
        item.setId(id);
        return (StudentBadge)this.repository.save(item);
    }

    @Override
    public void delete(Long id) {
        if (!this.repository.existsById(id)) {
            throw new EntityNotFoundException("StudentBadge introuvable avec id : " + id);
        }
        this.repository.deleteById(id);
    }
}

