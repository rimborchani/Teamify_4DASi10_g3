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
import com.reboistn.gamification.entities.Badge;
import com.reboistn.gamification.entities.PointTransaction;
import com.reboistn.gamification.entities.StudentBadge;
import com.reboistn.gamification.entities.TeamPointTransaction;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

@Entity
public class GamificationRule {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String evenement;
    private Integer pointsAttribues;
    private Boolean active = true;
    @JsonIgnore
    @OneToMany(mappedBy="gamificationRule")
    private List<PointTransaction> pointTransactions = new ArrayList<PointTransaction>();
    @JsonIgnore
    @OneToMany(mappedBy="gamificationRule")
    private List<TeamPointTransaction> teamPointTransactions = new ArrayList<TeamPointTransaction>();
    @JsonIgnore
    @OneToMany(mappedBy="gamificationRule")
    private List<StudentBadge> studentBadges = new ArrayList<StudentBadge>();
    @JsonIgnore
    @OneToMany(mappedBy="gamificationRule")
    private List<Badge> badges = new ArrayList<Badge>();

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getNom() {
        return this.nom;
    }

    @Generated
    public String getEvenement() {
        return this.evenement;
    }

    @Generated
    public Integer getPointsAttribues() {
        return this.pointsAttribues;
    }

    @Generated
    public Boolean getActive() {
        return this.active;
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
    public List<StudentBadge> getStudentBadges() {
        return this.studentBadges;
    }

    @Generated
    public List<Badge> getBadges() {
        return this.badges;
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
    public void setEvenement(String evenement) {
        this.evenement = evenement;
    }

    @Generated
    public void setPointsAttribues(Integer pointsAttribues) {
        this.pointsAttribues = pointsAttribues;
    }

    @Generated
    public void setActive(Boolean active) {
        this.active = active;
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

    @JsonIgnore
    @Generated
    public void setStudentBadges(List<StudentBadge> studentBadges) {
        this.studentBadges = studentBadges;
    }

    @JsonIgnore
    @Generated
    public void setBadges(List<Badge> badges) {
        this.badges = badges;
    }

    @Generated
    public GamificationRule() {
    }

    @Generated
    public GamificationRule(Long id, String nom, String evenement, Integer pointsAttribues, Boolean active, List<PointTransaction> pointTransactions, List<TeamPointTransaction> teamPointTransactions, List<StudentBadge> studentBadges, List<Badge> badges) {
        this.id = id;
        this.nom = nom;
        this.evenement = evenement;
        this.pointsAttribues = pointsAttribues;
        this.active = active;
        this.pointTransactions = pointTransactions;
        this.teamPointTransactions = teamPointTransactions;
        this.studentBadges = studentBadges;
        this.badges = badges;
    }
}

