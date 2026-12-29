/*
 * Decompiled with CFR 0.152.
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.GamificationEvent;
import java.util.List;

public interface igamificationevent {
    public GamificationEvent create(GamificationEvent var1);

    public List<GamificationEvent> findAll();

    public GamificationEvent findById(Long var1);

    public GamificationEvent update(Long var1, GamificationEvent var2);

    public void delete(Long var1);
}

