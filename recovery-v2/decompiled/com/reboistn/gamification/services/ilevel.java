/*
 * Decompiled with CFR 0.152.
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.Level;
import java.util.List;

public interface ilevel {
    public Level create(Level var1);

    public List<Level> findAll();

    public Level findById(Long var1);

    public Level update(Long var1, Level var2);

    public void delete(Long var1);
}

