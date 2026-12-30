/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.Entity
 *  jakarta.persistence.FetchType
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  lombok.Generated
 */
package com.reboistn.gamification.entities;

import com.reboistn.gamification.entities.GamificationEvent;
import com.reboistn.gamification.entities.GamificationRule;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Generated;

@Entity
public class TeamPointTransaction {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long teamId;
    private Integer points;
    private String motif;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="event_id")
    private GamificationEvent gamificationEvent;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="rule_id")
    private GamificationRule gamificationRule;

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Long getTeamId() {
        return this.teamId;
    }

    @Generated
    public Integer getPoints() {
        return this.points;
    }

    @Generated
    public String getMotif() {
        return this.motif;
    }

    @Generated
    public GamificationEvent getGamificationEvent() {
        return this.gamificationEvent;
    }

    @Generated
    public GamificationRule getGamificationRule() {
        return this.gamificationRule;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    @Generated
    public void setPoints(Integer points) {
        this.points = points;
    }

    @Generated
    public void setMotif(String motif) {
        this.motif = motif;
    }

    @Generated
    public void setGamificationEvent(GamificationEvent gamificationEvent) {
        this.gamificationEvent = gamificationEvent;
    }

    @Generated
    public void setGamificationRule(GamificationRule gamificationRule) {
        this.gamificationRule = gamificationRule;
    }

    @Generated
    public TeamPointTransaction() {
    }

    @Generated
    public TeamPointTransaction(Long id, Long teamId, Integer points, String motif, GamificationEvent gamificationEvent, GamificationRule gamificationRule) {
        this.id = id;
        this.teamId = teamId;
        this.points = points;
        this.motif = motif;
        this.gamificationEvent = gamificationEvent;
        this.gamificationRule = gamificationRule;
    }
}

