package tn.esprit.skillexchange.entity;
import jakarta.persistence.*;
import lombok.*;
import tn.esprit.skillexchange.enums.StatutQuiz;

import java.time.LocalDateTime;
import java.util.*;
@Entity @Getter @Setter @NoArgsConstructor
public class Quiz {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "id_session")
    private SessionEchange session;
    private UUID idEtudiant;
    private String competenceTestee;
    private int scoreMinimum;
    private Integer score;     // null until passed
    @Enumerated(EnumType.STRING)
    private StatutQuiz statut;
    private LocalDateTime datePassage;
}
