package com.reboistn.gamification.dto;

import java.time.Instant;
import java.util.UUID;

public record QuizTermineEvent(String eventId, String eventType, Instant occurredAt,
                               Long quizId, Long sessionId, UUID idEtudiant,
                               String competence, Integer score, String statut) {}