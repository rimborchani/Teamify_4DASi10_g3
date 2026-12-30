/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonIgnore
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.OneToMany
 *  lombok.Generated
 */
package com.reboistn.gamification.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.reboistn.gamification.entities.PointTransaction;
import com.reboistn.gamification.entities.TeamPointTransaction;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

@Entity
public class GamificationEvent {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private String eventCode;
    private String eventType;
    private String statut;
    private LocalDateTime dateReception;
    @JsonIgnore
    @OneToMany(mappedBy="gamificationEvent")
    private List<PointTransaction> pointTransactions = new ArrayList<PointTransaction>();
    @JsonIgnore
    @OneToMany(mappedBy="gamificationEvent")
    private List<TeamPointTransaction> teamPointTransactions = new ArrayList<TeamPointTransaction>();

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getEventCode() {
        return this.eventCode;
    }

    @Generated
    public String getEventType() {
        return this.eventType;
    }

    @Generated
    public String getStatut() {
        return this.statut;
    }

    @Generated
    public LocalDateTime getDateReception() {
        return this.dateReception;
    }

    @Generated
    public List<PointTransaction> getPointTransactions() {
        return this.pointTransactions;
    }

    @Generated
    public List<TeamPointTransaction> getTeamPointTransactions() {
        return this.teamPointTransactions;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    @Generated
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    @Generated
    public void setStatut(String statut) {
        this.statut = statut;
    }

    @Generated
    public void setDateReception(LocalDateTime dateReception) {
        this.dateReception = dateReception;
    }

    @JsonIgnore
    @Generated
    public void setPointTransactions(List<PointTransaction> pointTransactions) {
        this.pointTransactions = pointTransactions;
    }

    @JsonIgnore
    @Generated
    public void setTeamPointTransactions(List<TeamPointTransaction> teamPointTransactions) {
        this.teamPointTransactions = teamPointTransactions;
    }

    @Generated
    public GamificationEvent() {
    }

    @Generated
    public GamificationEvent(Long id, String eventCode, String eventType, String statut, LocalDateTime dateReception, List<PointTransaction> pointTransactions, List<TeamPointTransaction> teamPointTransactions) {
        this.id = id;
        this.eventCode = eventCode;
        this.eventType = eventType;
        this.statut = statut;
        this.dateReception = dateReception;
        this.pointTransactions = pointTransactions;
        this.teamPointTransactions = teamPointTransactions;
    }
}

