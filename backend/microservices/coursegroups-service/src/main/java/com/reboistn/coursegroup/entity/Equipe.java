package com.reboistn.coursegroup.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "equipes")
public class Equipe {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nom;

    @Column()
    private String embleme;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private VersionGroupes version;

    @OneToMany(mappedBy = "equipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Affectation> affectations = new ArrayList<>();

    public UUID getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmbleme() { return embleme; }
    public void setEmbleme(String embleme) { this.embleme = embleme; }
    public VersionGroupes getVersion() { return version; }
    public void setVersion(VersionGroupes version) { this.version = version; }
    public List<Affectation> getAffectations() { return affectations; }

    /** Dérivé des affectations : une seule source de vérité. */
    public List<String> getEtudiantIds() {
        return affectations.stream().map(Affectation::getIdEtudiant).toList();
    }

    public Affectation affecter(String idEtudiant) {
        Affectation a = new Affectation();
        a.setEquipe(this);
        a.setIdEtudiant(idEtudiant);
        a.setDateAffectation(LocalDateTime.now().toString());
        affectations.add(a);
        return a;
    }
}
