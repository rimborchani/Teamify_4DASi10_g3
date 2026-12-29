/*
 * Decompiled with CFR 0.152.
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.Badge;
import java.util.List;

public interface ibadge {
    public Badge create(Badge var1);

    public List<Badge> findAll();

    public Badge findById(Long var1);

    public Badge update(Long var1, Badge var2);

    public void delete(Long var1);
}

