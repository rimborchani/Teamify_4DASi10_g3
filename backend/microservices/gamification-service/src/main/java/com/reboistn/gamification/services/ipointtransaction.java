/*
 * Decompiled with CFR 0.152.
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.PointTransaction;
import java.util.List;

public interface ipointtransaction {
    public PointTransaction create(PointTransaction var1);

    public List<PointTransaction> findAll();

    public PointTransaction findById(Long var1);

    public PointTransaction update(Long var1, PointTransaction var2);

    public void delete(Long var1);
}

