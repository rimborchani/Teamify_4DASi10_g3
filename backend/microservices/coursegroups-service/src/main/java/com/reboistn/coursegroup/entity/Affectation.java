package com.reboistn.coursegroup.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "affectations")
public class Affectation {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String dateAffectation;

    @Column(nullable = false)
    private String idEtudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Equipe equipe;

    public UUID getId() { return id; }
    public String getDateAffectation() { return dateAffectation; }
    public void setDateAffectation(String dateAffectation) { this.dateAffectation = dateAffectation; }
    public String getIdEtudiant() { return idEtudiant; }
    public void setIdEtudiant(String idEtudiant) { this.idEtudiant = idEtudiant; }
    public Equipe getEquipe() { return equipe; }
    public void setEquipe(Equipe equipe) { this.equipe = equipe; }
}
