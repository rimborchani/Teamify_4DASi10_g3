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

import com.reboistn.gamification.entities.Badge;
import com.reboistn.gamification.entities.GamificationRule;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;
import lombok.Generated;

@Entity
public class StudentBadge {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long studentId;
    private LocalDateTime dateObtention;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="badge_id", nullable=false)
    private Badge badge;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="rule_id")
    private GamificationRule gamificationRule;

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public Long getStudentId() {
        return this.studentId;
    }

    @Generated
    public LocalDateTime getDateObtention() {
        return this.dateObtention;
    }

    @Generated
    public Badge getBadge() {
        return this.badge;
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
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    @Generated
    public void setDateObtention(LocalDateTime dateObtention) {
        this.dateObtention = dateObtention;
    }

    @Generated
    public void setBadge(Badge badge) {
        this.badge = badge;
    }

    @Generated
    public void setGamificationRule(GamificationRule gamificationRule) {
        this.gamificationRule = gamificationRule;
    }

    @Generated
    public StudentBadge() {
    }

    @Generated
    public StudentBadge(Long id, Long studentId, LocalDateTime dateObtention, Badge badge, GamificationRule gamificationRule) {
        this.id = id;
        this.studentId = studentId;
        this.dateObtention = dateObtention;
        this.badge = badge;
        this.gamificationRule = gamificationRule;
    }
}

