package com.reboistn.gamification.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor

public class GamificationRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String evenement;
    private Integer pointsAttribues;
    private Boolean active = true;

    @JsonIgnore
    @OneToMany(mappedBy = "gamificationRule")
    private List<PointTransaction> pointTransactions = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "gamificationRule")
    private List<TeamPointTransaction> teamPointTransactions = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "gamificationRule")
    private List<StudentBadge> studentBadges = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "gamificationRule")
    private List<Badge> badges = new ArrayList<>();
}
