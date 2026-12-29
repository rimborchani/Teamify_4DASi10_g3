/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonIgnore
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.FetchType
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  jakarta.persistence.OneToMany
 *  lombok.Generated
 */
package com.reboistn.gamification.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.reboistn.gamification.entities.GamificationRule;
import com.reboistn.gamification.entities.StudentBadge;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

@Entity
public class Badge {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String nom;
    @Column(length=1000)
    private String description;
    private String imageUrl;
    private String type;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="rule_id")
    private GamificationRule gamificationRule;
    @JsonIgnore
    @OneToMany(mappedBy="badge")
    private List<StudentBadge> studentBadges = new ArrayList<StudentBadge>();

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getNom() {
        return this.nom;
    }

    @Generated
    public String getDescription() {
        return this.description;
    }

    @Generated
    public String getImageUrl() {
        return this.imageUrl;
    }

    @Generated
    public String getType() {
        return this.type;
    }

    @Generated
    public GamificationRule getGamificationRule() {
        return this.gamificationRule;
    }

    @Generated
    public List<StudentBadge> getStudentBadges() {
        return this.studentBadges;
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
    public void setDescription(String description) {
        this.description = description;
    }

    @Generated
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Generated
    public void setType(String type) {
        this.type = type;
    }

    @Generated
    public void setGamificationRule(GamificationRule gamificationRule) {
        this.gamificationRule = gamificationRule;
    }

    @JsonIgnore
    @Generated
    public void setStudentBadges(List<StudentBadge> studentBadges) {
        this.studentBadges = studentBadges;
    }

    @Generated
    public Badge() {
    }

    @Generated
    public Badge(Long id, String nom, String description, String imageUrl, String type, GamificationRule gamificationRule, List<StudentBadge> studentBadges) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.imageUrl = imageUrl;
        this.type = type;
        this.gamificationRule = gamificationRule;
        this.studentBadges = studentBadges;
    }
}

