package com.reboistn.coursegroup.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "projets")
public class Project {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false)
    private LocalDate dateLimite;

    @Column(nullable = false)
    private int tailleEquipeMin;

    @Column(nullable = false)
    private int tailleEquipeMax;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ClassRoom classe;

    public UUID getId() { return id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public LocalDate getDateLimite() { return dateLimite; }
    public void setDateLimite(LocalDate dateLimite) { this.dateLimite = dateLimite; }
    public int getTailleEquipeMin() { return tailleEquipeMin; }
    public void setTailleEquipeMin(int tailleEquipeMin) { this.tailleEquipeMin = tailleEquipeMin; }
    public int getTailleEquipeMax() { return tailleEquipeMax; }
    public void setTailleEquipeMax(int tailleEquipeMax) { this.tailleEquipeMax = tailleEquipeMax; }
    public ClassRoom getClasse() { return classe; }
    public void setClasse(ClassRoom classe) { this.classe = classe; }
}
