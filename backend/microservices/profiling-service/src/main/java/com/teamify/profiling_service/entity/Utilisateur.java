package com.teamify.profiling_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.Locale;

@Entity
@Table(name = "utilisateurs", indexes = @Index(name = "idx_utilisateurs_role", columnList = "role"))
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
public class Utilisateur extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // ---------- Authentification ----------
    private Boolean actif;

    private String motDePasseHash;

    private String codeActivationHash;

    private Instant codeExpiration;

    private Integer tentativesCode;

    private String jetonHash;

    private Instant jetonExpiration;

    /** E-mail toujours en minuscules : les autres services peuvent le chercher sans ambiguïté. */
    @PrePersist
    @PreUpdate
    void normaliser() {
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }
}