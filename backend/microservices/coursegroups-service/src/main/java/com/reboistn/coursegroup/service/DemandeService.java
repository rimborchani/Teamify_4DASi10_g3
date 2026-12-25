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
public class DemandeService {

    private final DemandeRepository demandes;
    private final VersionGroupesRepository versions;
    private final ProjectService projets;

    public DemandeService(DemandeRepository demandes, VersionGroupesRepository versions, ProjectService projets) {
        this.demandes = demandes;
        this.versions = versions;
        this.projets = projets;
    }

    public Demande trouver(UUID id) {
        return demandes.findById(id).orElseThrow(() -> new NotFoundException("Demande introuvable : " + id));
    }

    public List<DemandeResponse> lister() { return demandes.findAll().stream().map(DemandeResponse::from).toList(); }

    public DemandeResponse lire(UUID id) { return DemandeResponse.from(trouver(id)); }

    public void supprimer(UUID id) {
        Demande e = trouver(id);
        if (versions.existsByDemandeId(id)) throw new ConflictException("Cette demande a des versions (historique)");
        demandes.delete(e);
    }

    public DemandeResponse creer(DemandeRequest r) {
        Demande d = new Demande();
        d.setProjet(projets.trouver(r.projetId()));
        remplir(d, r.demandeur(), r.parametres());
        return DemandeResponse.from(demandes.save(d));
    }

    public DemandeResponse modifier(UUID id, DemandeUpdateRequest r) {
        Demande d = enAttente(id);
        remplir(d, r.demandeur(), r.parametres());
        return DemandeResponse.from(d);
    }

    public DemandeResponse soumettre(UUID id) {
        Demande d = enAttente(id);
        d.soumettre();
        return DemandeResponse.from(d);
    }

    private Demande enAttente(UUID id) {
        Demande d = trouver(id);
        if (d.getStatut() != StatutDemande.EN_ATTENTE) throw new ConflictException("La demande est déjà soumise");
        return d;
    }

    private void remplir(Demande d, String demandeur, Map<String, String> parametres) {
        d.setDemandeur(demandeur);
        d.getParametres().clear();
        if (parametres != null) d.getParametres().putAll(parametres);
    }
}
