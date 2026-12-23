package com.teamify.profiling_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "questions", indexes = @Index(name = "idx_questions_quiz", columnList = "quiz_id"))
@Getter
@Setter
public class Question extends BaseEntity {

    @Column(nullable = false, length = 2000)
    private String texte;

    /** Ne jamais renvoyer ce champ à l'étudiant (voir les DTO). */
    @Column(nullable = false, length = 1000)
    private String reponseCorrecte;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id")
    private QuizEvaluation quiz;
}
