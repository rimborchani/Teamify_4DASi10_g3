package tn.esprit.skillexchange.entity;
import jakarta.persistence.*;
import lombok.*;
import tn.esprit.skillexchange.enums.StatutDemande;

import java.time.LocalDateTime;
import java.util.*;
@Entity @Getter @Setter @NoArgsConstructor
public class DemandeCompetence {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private UUID idEtudiant;   // from the profiling service
    private String competenceProposee;
    private String competenceRecherchee;
    private int niveauPropose;
    private Integer niveauActuel;   // level in the wanted skill, 0 = beginner
    @Enumerated(EnumType.STRING)
    private StatutDemande statut;
    private LocalDateTime dateCreation;


}
