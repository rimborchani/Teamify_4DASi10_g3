/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonIgnore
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
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

@Entity
public class Level {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private Integer pointsMinimum;
    private Integer pointsMaximum;
    @JsonIgnore
    @OneToMany(mappedBy="level")
    private List<PointTransaction> pointTransactions = new ArrayList<PointTransaction>();

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getNom() {
        return this.nom;
    }

    @Generated
    public Integer getPointsMinimum() {
        return this.pointsMinimum;
    }

    @Generated
    public Integer getPointsMaximum() {
        return this.pointsMaximum;
    }

    @Generated
    public List<PointTransaction> getPointTransactions() {
        return this.pointTransactions;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setNom(String nom) {
        this.nom = nom;
    }

    @Generated
    public void setPointsMinimum(Integer pointsMinimum) {
        this.pointsMinimum = pointsMinimum;
    }

    @Generated
    public void setPointsMaximum(Integer pointsMaximum) {
        this.pointsMaximum = pointsMaximum;
    }

    @JsonIgnore
    @Generated
    public void setPointTransactions(List<PointTransaction> pointTransactions) {
        this.pointTransactions = pointTransactions;
    }

    @Generated
    public Level() {
    }

    @Generated
    public Level(Long id, String nom, Integer pointsMinimum, Integer pointsMaximum, List<PointTransaction> pointTransactions) {
        this.id = id;
        this.nom = nom;
        this.pointsMinimum = pointsMinimum;
        this.pointsMaximum = pointsMaximum;
        this.pointTransactions = pointTransactions;
    }
}

