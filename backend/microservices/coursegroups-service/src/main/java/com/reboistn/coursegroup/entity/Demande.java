package com.reboistn.coursegroup.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "demandes_constitution")
public class Demande {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatutDemande statut = StatutDemande.EN_ATTENTE;

    @ElementCollection
    @MapKeyColumn(name = "cle")
    @Column(name = "valeur")
    private Map<String, String> parametres = new LinkedHashMap<>();

    @Column(nullable = false)
    private String demandeur;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Project projet;

    public UUID getId() { return id; }
    public StatutDemande getStatut() { return statut; }
    public void setStatut(StatutDemande statut) { this.statut = statut; }
    public Map<String, String> getParametres() { return parametres; }
    public String getDemandeur() { return demandeur; }
    public void setDemandeur(String demandeur) { this.demandeur = demandeur; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public Project getProjet() { return projet; }
    public void setProjet(Project projet) { this.projet = projet; }

    public void soumettre() { statut = StatutDemande.SOUMISE; }
}
