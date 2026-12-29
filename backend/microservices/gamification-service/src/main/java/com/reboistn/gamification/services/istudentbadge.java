/*
 * Decompiled with CFR 0.152.
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.StudentBadge;
import java.util.List;

public interface istudentbadge {
    public StudentBadge create(StudentBadge var1);

    public List<StudentBadge> findAll();

    public StudentBadge findById(Long var1);

    public StudentBadge update(Long var1, StudentBadge var2);

    public void delete(Long var1);
}

