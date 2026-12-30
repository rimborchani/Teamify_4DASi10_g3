package com.reboistn.coursegroup.service;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.entity.*;
import com.reboistn.coursegroup.exception.*;
import com.reboistn.coursegroup.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projets;
    private final DemandeRepository demandes;
    private final ClassRoomService classes;

    public ProjectService(ProjectRepository projets, DemandeRepository demandes, ClassRoomService classes) {
        this.projets = projets;
        this.demandes = demandes;
        this.classes = classes;
    }

    public Project trouver(UUID id) {
        return projets.findById(id).orElseThrow(() -> new NotFoundException("Projet introuvable : " + id));
    }

    public List<ProjectResponse> lister() { return projets.findAll().stream().map(ProjectResponse::from).toList(); }

    public ProjectResponse lire(UUID id) { return ProjectResponse.from(trouver(id)); }

    public void supprimer(UUID id) {
        Project e = trouver(id);
        if (demandes.existsByProjetId(id)) throw new ConflictException("Ce projet a des demandes de constitution");
        projets.delete(e);
    }

    public ProjectResponse creer(ProjectRequest r) {
        return ProjectResponse.from(projets.save(remplir(new Project(), r)));
    }

    public ProjectResponse modifier(UUID id, ProjectRequest r) {
        Project p = trouver(id);
        if (!p.getClasse().getId().equals(r.classeId()) && demandes.existsByProjetId(id)) {
            throw new ConflictException("Impossible de changer la classe d'un projet qui a des demandes");
        }
        return ProjectResponse.from(remplir(p, r));
    }

    private Project remplir(Project p, ProjectRequest r) {
        p.setTitre(r.titre());
        p.setDateLimite(r.dateLimite());
        p.setTailleEquipeMin(r.tailleEquipeMin());
        p.setTailleEquipeMax(r.tailleEquipeMax());
        p.setClasse(classes.trouver(r.classeId()));
        return p;
    }
}
