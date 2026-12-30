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
import com.reboistn.gamification.entities.Level;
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
public class PointTransaction {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String studentId;
    private Integer points;
    private String motif;
    private LocalDateTime dateAttribution;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="event_id")
    private GamificationEvent gamificationEvent;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="rule_id")
    private GamificationRule gamificationRule;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="level_id")
    private Level level;

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getStudentId() {
        return this.studentId;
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
    public LocalDateTime getDateAttribution() {
        return this.dateAttribution;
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
    public Level getLevel() {
        return this.level;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setStudentId(String studentId) {
        this.studentId = studentId;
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
    public void setDateAttribution(LocalDateTime dateAttribution) {
        this.dateAttribution = dateAttribution;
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
    public void setLevel(Level level) {
        this.level = level;
    }

    @Generated
    public PointTransaction() {
    }

    @Generated
    public PointTransaction(Long id, String studentId, Integer points, String motif, LocalDateTime dateAttribution, GamificationEvent gamificationEvent, GamificationRule gamificationRule, Level level) {
        this.id = id;
        this.studentId = studentId;
        this.points = points;
        this.motif = motif;
        this.dateAttribution = dateAttribution;
        this.gamificationEvent = gamificationEvent;
        this.gamificationRule = gamificationRule;
        this.level = level;
    }
}

