package tn.esprit.skillexchange.entity;
import jakarta.persistence.*;
import lombok.*;
import tn.esprit.skillexchange.enums.StatutAppariement;

import java.time.LocalDateTime;
import java.util.*;
@Entity @Getter @Setter @NoArgsConstructor
public class Appariement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "id_demande_a")
    private DemandeCompetence demandeA;
    @ManyToOne @JoinColumn(name = "id_demande_b")
    private DemandeCompetence demandeB;
    private Double scoreCompatibilite;
    @Enumerated(EnumType.STRING)
    private StatutAppariement statut;
    private LocalDateTime dateAppariement;
    private Boolean accepteA;
    private Boolean accepteB;

    public boolean concerne(UUID idEtudiant) {
        return demandeA.getIdEtudiant().equals(idEtudiant)
                || demandeB.getIdEtudiant().equals(idEtudiant);
    }

}
