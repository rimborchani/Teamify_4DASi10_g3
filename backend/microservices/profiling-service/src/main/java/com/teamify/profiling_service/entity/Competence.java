package com.teamify.profiling_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "competences",
        indexes = @Index(name = "idx_competences_etudiant", columnList = "etudiant_id"))
@Getter
@Setter
public class Competence extends BaseEntity {

    @Column(nullable = false)
    private String nom;

    /** De 1 à 5. */
    @Min(1)
    @Max(5)
    private int niveau;

    /** DECLAREE ou CERTIFIEE (voir Statuts). */
    @Column(nullable = false, length = 20)
    private String statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToMany(mappedBy = "competencesCertifiees")
    private List<QuizEvaluation> quizCertifiants = new ArrayList<>();
}
