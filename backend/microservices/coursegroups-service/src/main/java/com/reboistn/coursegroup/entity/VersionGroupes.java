package com.reboistn.coursegroup.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "versions_groupes")
public class VersionGroupes {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private int numeroVersion;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private SourceVersion source;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatutVersion statut = StatutVersion.BROUILLON;

    @ElementCollection
    @MapKeyColumn(name = "cle")
    @Column(name = "valeur")
    private Map<String, Double> indicateursQualite = new LinkedHashMap<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Demande demande;

    @OneToMany(mappedBy = "version", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Equipe> equipes = new ArrayList<>();

    @Version
    private Long verrou;

    public UUID getId() { return id; }
    public int getNumeroVersion() { return numeroVersion; }
    public void setNumeroVersion(int numeroVersion) { this.numeroVersion = numeroVersion; }
    public SourceVersion getSource() { return source; }
    public void setSource(SourceVersion source) { this.source = source; }
    public StatutVersion getStatut() { return statut; }
    public void setStatut(StatutVersion statut) { this.statut = statut; }
    public Map<String, Double> getIndicateursQualite() { return indicateursQualite; }
    public Demande getDemande() { return demande; }
    public void setDemande(Demande demande) { this.demande = demande; }
    public List<Equipe> getEquipes() { return equipes; }
    public Long getVerrou() { return verrou; }
    public void setVerrou(Long verrou) { this.verrou = verrou; }

    public void valider() { statut = StatutVersion.VALIDEE; }
    public void publier() { statut = StatutVersion.PUBLIEE; }
    public void archiver() { statut = StatutVersion.ARCHIVEE; }

    /** Retire l'affectation de l'équipe source et en crée une dans la cible. */
    public Affectation deplacerEtudiant(String idEtudiant, Equipe source, Equipe cible) {
        if (!source.getAffectations().removeIf(a -> a.getIdEtudiant().equals(idEtudiant))) {
            throw new IllegalArgumentException("L'étudiant n'est pas dans l'équipe source");
        }
        return cible.affecter(idEtudiant);
    }
}
