package com.reboistn.gamification.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Level {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private Integer pointsMinimum;
    private Integer pointsMaximum;

    @JsonIgnore
    @OneToMany(mappedBy = "level")
    private List<PointTransaction> pointTransactions = new ArrayList<>();
}
