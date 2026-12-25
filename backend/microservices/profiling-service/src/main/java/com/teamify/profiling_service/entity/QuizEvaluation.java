package com.teamify.profiling_service.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quiz_evaluations", indexes = {
        @Index(name = "idx_quiz_etudiant", columnList = "etudiant_id"),
        // accélère « les quiz à valider d'un enseignant »
        @Index(name = "idx_quiz_enseignant_statut", columnList = "enseignant_id, statut_validation")
})
@Getter
@Setter
public class QuizEvaluation extends BaseEntity {

    @Column(nullable = false)
    private String titre;

    /** Score sur 20. */
    @DecimalMin("0.0")
    @DecimalMax("20.0")
    private double scoreObtenu;

    /** A_PASSER, EN_ATTENTE_VALIDATION, VALIDE ou REFUSE (voir Statuts). */
    @Column(name = "statut_validation", nullable = false, length = 30)
    private String statutValidation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

    @ManyToMany
    @JoinTable(name = "quiz_competences",
            joinColumns = @JoinColumn(name = "quiz_id"),
            inverseJoinColumns = @JoinColumn(name = "competence_id"))
    private List<Competence> competencesCertifiees = new ArrayList<>();

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions = new ArrayList<>();
}
