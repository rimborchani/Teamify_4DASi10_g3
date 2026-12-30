/*
 * Decompiled with CFR 0.152.
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.GamificationRule;
import java.util.List;

public interface igamificationrule {
    public GamificationRule create(GamificationRule var1);

    public List<GamificationRule> findAll();

    public GamificationRule findById(Long var1);

    public GamificationRule update(Long var1, GamificationRule var2);

    public void delete(Long var1);
}

