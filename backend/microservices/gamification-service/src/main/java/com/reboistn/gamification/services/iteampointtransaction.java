/*
 * Decompiled with CFR 0.152.
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.entities.TeamPointTransaction;
import java.util.List;

public interface iteampointtransaction {
    public TeamPointTransaction create(TeamPointTransaction var1);

    public List<TeamPointTransaction> findAll();

    public TeamPointTransaction findById(Long var1);

    public TeamPointTransaction update(Long var1, TeamPointTransaction var2);

    public void delete(Long var1);
}

