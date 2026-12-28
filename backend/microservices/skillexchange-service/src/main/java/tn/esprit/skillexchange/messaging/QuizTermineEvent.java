package tn.esprit.skillexchange.messaging;

import tn.esprit.skillexchange.entity.Quiz;
import java.time.Instant;
import java.util.UUID;

public record QuizTermineEvent(String eventId, String eventType, Instant occurredAt,
                               Long quizId, Long sessionId, UUID idEtudiant, String competence,
                               Integer score, String statut) {

    public static QuizTermineEvent of(Quiz quiz) {
        return new QuizTermineEvent(UUID.randomUUID().toString(), "QuizTermine",
                Instant.now(), quiz.getId(), quiz.getSession().getId(),
                quiz.getIdEtudiant(), quiz.getCompetenceTestee(),
                quiz.getScore(), quiz.getStatut().name());
    }
}