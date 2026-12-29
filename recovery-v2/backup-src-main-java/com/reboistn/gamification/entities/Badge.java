package com.reboistn.gamification.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Badge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(length = 1000)
    private String description;

    private String imageUrl;
    private String type;

    // Une règle peut débloquer plusieurs badges; la règle est facultative.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id")
    private GamificationRule gamificationRule;

    @JsonIgnore
    @OneToMany(mappedBy = "badge")
    private List<StudentBadge> studentBadges = new ArrayList<>();
}
