package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.StudentBadge;
import java.util.List;

public interface istudentbadge {
    StudentBadge create(StudentBadge item);
    List<StudentBadge> findAll();
    StudentBadge findById(Long id);
    StudentBadge update(Long id, StudentBadge item);
    void delete(Long id);
}
