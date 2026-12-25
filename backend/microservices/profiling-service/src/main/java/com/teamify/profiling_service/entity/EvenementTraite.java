package com.teamify.profiling_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

/**
 * Journal des messages asynchrones déjà reçus des autres microservices.
 * Un broker peut livrer deux fois le même message : si (source, eventId) existe déjà,
 * le message est ignoré. La date de réception est {@code createdAt}.
 */
@Entity
@Table(name = "evenements_traites",
        uniqueConstraints = @UniqueConstraint(name = "uk_evenement_source_id", columnNames = {"source", "event_id"}))
@Getter
@Setter
public class EvenementTraite extends BaseEntity {

    /** Microservice émetteur (ex. "gamification-service"). */
    @Column(nullable = false, length = 50)
    private String source;

    /** Identifiant unique du message, fourni par l'émetteur. */
    @Column(name = "event_id", nullable = false, length = 100)
    private String eventId;

    /** Type du message (ex. "SESSION_TERMINEE"). */
    @Column(nullable = false, length = 100)
    private String type;
}
