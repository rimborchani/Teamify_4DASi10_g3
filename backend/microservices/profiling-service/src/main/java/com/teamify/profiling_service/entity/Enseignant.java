package com.teamify.profiling_service.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "enseignants",
        indexes = @Index(name = "idx_enseignants_administrateur", columnList = "administrateur_id"))
@Getter
@Setter
public class Enseignant extends Utilisateur {

    /** Identifiant du module, géré par un autre microservice (simple référence, pas de clé étrangère). */
    @Column(name = "module_id")
    private String moduleId;

    /** Identifiants des classes, gérés par un autre microservice (simples références). */
    @ElementCollection
    @CollectionTable(name = "enseignant_classes", joinColumns = @JoinColumn(name = "enseignant_id"))
    @Column(name = "class_id")
    private List<String> classIds = new ArrayList<>();

    // Champ visé par Administrateur.enseignants (mappedBy = "administrateur")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrateur_id")
    private Administrateur administrateur;
}
