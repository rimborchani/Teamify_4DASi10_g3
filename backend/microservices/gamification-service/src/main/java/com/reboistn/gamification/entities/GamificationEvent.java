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
public class GamificationEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventCode;

    private String eventType;
    private String statut;
    private LocalDateTime dateReception;

    @JsonIgnore
    @OneToMany(mappedBy = "gamificationEvent")
    private List<PointTransaction> pointTransactions = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "gamificationEvent")
    private List<TeamPointTransaction> teamPointTransactions = new ArrayList<>();
}
