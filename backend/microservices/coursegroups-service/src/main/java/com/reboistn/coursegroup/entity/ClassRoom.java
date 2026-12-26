package com.reboistn.coursegroup.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "classes")
public class ClassRoom {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String anneeUniversitaire;

    @ElementCollection
    @CollectionTable(name = "classe_etudiants")
    @Column(name = "etudiant_id", nullable = false)
    private List<String> etudiantIds = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Course course;

    public UUID getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getAnneeUniversitaire() { return anneeUniversitaire; }
    public void setAnneeUniversitaire(String anneeUniversitaire) { this.anneeUniversitaire = anneeUniversitaire; }
    public List<String> getEtudiantIds() { return etudiantIds; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
}
