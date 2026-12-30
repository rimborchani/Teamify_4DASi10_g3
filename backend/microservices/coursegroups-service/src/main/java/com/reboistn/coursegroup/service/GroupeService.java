package com.reboistn.coursegroup.service;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.entity.*;
import com.reboistn.coursegroup.exception.*;
import com.reboistn.coursegroup.producer.AffectationsEvent;
import com.reboistn.coursegroup.producer.GroupesProducer;
import com.reboistn.coursegroup.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class GroupeService {

    private final VersionGroupesRepository versions;
    private final EquipeRepository equipes;
    private final AffectationRepository affectations;
    private final DemandeService demandes;
    private final GroupesProducer groupesProducer;

    public GroupeService(VersionGroupesRepository versions, EquipeRepository equipes,
                         AffectationRepository affectations, DemandeService demandes,
                         GroupesProducer groupesProducer) {
        this.versions = versions;
        this.equipes = equipes;
        this.affectations = affectations;
        this.demandes = demandes;
        this.groupesProducer = groupesProducer;
    }

    // ----- Versions -----
    public List<VersionResponse> listerVersions() { return versions.findAll().stream().map(VersionResponse::from).toList(); }

    public VersionResponse lireVersion(UUID id) { return VersionResponse.from(version(id)); }

    public List<VersionResponse> historique(UUID projetId) {
        return versions.findByDemandeProjetIdOrderByNumeroVersionAsc(projetId).stream().map(VersionResponse::from).toList();
    }

    public VersionResponse enregistrer(VersionRequest r) {
        Demande d = demandes.trouver(r.demandeId());
        if (d.getStatut() != StatutDemande.SOUMISE) throw new ConflictException("La demande doit d'abord être soumise");
        VersionGroupes v = new VersionGroupes();
        v.setDemande(d);
        v.setSource(r.source());
        v.setNumeroVersion(versions.findByDemandeProjetIdOrderByNumeroVersionAsc(d.getProjet().getId()).stream()
                .mapToInt(VersionGroupes::getNumeroVersion).max().orElse(0) + 1);
        if (r.indicateursQualite() != null) v.getIndicateursQualite().putAll(r.indicateursQualite());
        for (EquipeIn in : r.equipes()) {
            Equipe e = new Equipe();
            e.setVersion(v);
            e.setNom(in.nom());
            e.setEmbleme(in.embleme());
            v.getEquipes().add(e);
            for (String idEtudiant : in.etudiantIds()) {
                verifierAffectable(v, idEtudiant);
                e.affecter(idEtudiant);
            }
        }
        return VersionResponse.from(versions.save(v));
    }

    public VersionResponse modifierVersion(UUID id, VersionUpdateRequest r) {
        VersionGroupes v = brouillon(version(id));
        v.getIndicateursQualite().clear();
        if (r.indicateursQualite() != null) v.getIndicateursQualite().putAll(r.indicateursQualite());
        return VersionResponse.from(v);
    }

    public void supprimerVersion(UUID id) { versions.delete(brouillon(version(id))); }

    public VersionResponse deplacer(UUID id, DeplacementRequest r) {
        VersionGroupes v = brouillon(version(id));
        if (r.equipeSourceId().equals(r.equipeCibleId())) throw new ConflictException("Source et cible identiques");
        Equipe source = equipe(r.equipeSourceId());
        Equipe cible = equipe(r.equipeCibleId());
        if (!source.getVersion().getId().equals(id) || !cible.getVersion().getId().equals(id)) {
            throw new ConflictException("Les deux équipes doivent appartenir à cette version");
        }
        if (!source.getEtudiantIds().contains(r.idEtudiant())) {
            throw new ConflictException("L'étudiant n'est pas dans l'équipe source");
        }
        affectations.save(v.deplacerEtudiant(r.idEtudiant(), source, cible));
        return VersionResponse.from(v);
    }

    public VersionResponse valider(UUID id) {
        VersionGroupes v = brouillon(version(id));
        Project p = v.getDemande().getProjet();
        if (v.getEquipes().isEmpty()) throw new ConflictException("La version ne contient aucune équipe");
        Set<String> affectes = new HashSet<>();
        for (Equipe e : v.getEquipes()) {
            int taille = e.getEtudiantIds().size();
            if (taille < p.getTailleEquipeMin() || taille > p.getTailleEquipeMax()) {
                throw new ConflictException("Taille non respectée pour l'équipe " + e.getNom() + " : " + taille);
            }
            for (String s : e.getEtudiantIds()) {
                if (!affectes.add(s)) throw new ConflictException("Étudiant affecté deux fois : " + s);
            }
        }
        if (!affectes.equals(new HashSet<>(p.getClasse().getEtudiantIds()))) {
            throw new ConflictException("Chaque étudiant de la classe doit être dans une équipe");
        }
        v.valider();
        return VersionResponse.from(v);
    }

    public VersionResponse publier(UUID id) {
        VersionGroupes v = version(id);
        if (v.getStatut() != StatutVersion.VALIDEE) throw new ConflictException("Seule une version validée peut être publiée");
        versions.findByDemandeProjetIdOrderByNumeroVersionAsc(v.getDemande().getProjet().getId()).stream()
                .filter(a -> a.getStatut() == StatutVersion.PUBLIEE)
                .forEach(VersionGroupes::archiver);
        v.publier();
        groupesProducer.envoyerNotification("Groupes publiés pour le projet : "
                + v.getDemande().getProjet().getId());
        v.getEquipes().forEach(e -> groupesProducer.envoyerEquipe(
                "Nouvelle équipe : " + e.getId() + " - " + e.getNom()));
        // Envoi des affectations à MS7
        var liste = v.getEquipes().stream()
                .flatMap(e -> e.getEtudiantIds().stream()
                        .map(etudiant -> new AffectationsEvent.Item(etudiant, e.getId().toString(), e.getNom())))
                .toList();
        groupesProducer.envoyerAffectations(new AffectationsEvent(
                v.getId().toString(), v.getDemande().getProjet().getId().toString(), liste));

        return VersionResponse.from(v);

    }

    // ----- Equipes -----
    public List<EquipeResponse> listerEquipes() { return equipes.findAll().stream().map(EquipeResponse::from).toList(); }

    public EquipeResponse lireEquipe(UUID id) { return EquipeResponse.from(equipe(id)); }

    public EquipeResponse creerEquipe(EquipeRequest r) {
        VersionGroupes v = brouillon(version(r.versionId()));
        Equipe e = new Equipe();
        e.setVersion(v);
        e.setNom(r.nom());
        e.setEmbleme(r.embleme());
        equipes.save(e);
        v.getEquipes().add(e);
        return EquipeResponse.from(e);
    }

    public EquipeResponse modifierEquipe(UUID id, EquipeUpdateRequest r) {
        Equipe e = equipe(id);
        brouillon(e.getVersion());
        e.setNom(r.nom());
        e.setEmbleme(r.embleme());
        return EquipeResponse.from(e);
    }

    public void supprimerEquipe(UUID id) {
        Equipe e = equipe(id);
        brouillon(e.getVersion()).getEquipes().remove(e);
    }

    // ----- Affectations -----
    public List<AffectationResponse> listerAffectations() {
        return affectations.findAll().stream().map(AffectationResponse::from).toList();
    }

    public AffectationResponse lireAffectation(UUID id) { return AffectationResponse.from(affectation(id)); }

    public AffectationResponse affecter(AffectationRequest r) {
        Equipe e = equipe(r.idEquipe());
        verifierAffectable(brouillon(e.getVersion()), r.idEtudiant());
        return AffectationResponse.from(affectations.save(e.affecter(r.idEtudiant())));
    }

    /** Remplace l'étudiant d'une affectation ; pour changer d'équipe, utiliser le déplacement. */
    public AffectationResponse modifierAffectation(UUID id, AffectationRequest r) {
        Affectation a = affectation(id);
        VersionGroupes v = brouillon(a.getEquipe().getVersion());
        if (!a.getEquipe().getId().equals(r.idEquipe())) throw new ConflictException("Utilisez le déplacement pour changer d'équipe");
        if (!a.getIdEtudiant().equals(r.idEtudiant())) {
            verifierAffectable(v, r.idEtudiant());
            a.setIdEtudiant(r.idEtudiant());
        }
        return AffectationResponse.from(a);
    }

    public void supprimerAffectation(UUID id) {
        Affectation a = affectation(id);
        brouillon(a.getEquipe().getVersion());
        a.getEquipe().getAffectations().remove(a);
    }

    // ----- Règles communes -----
    private void verifierAffectable(VersionGroupes v, String idEtudiant) {
        if (!v.getDemande().getProjet().getClasse().getEtudiantIds().contains(idEtudiant)) {
            throw new ConflictException("Étudiant hors de la classe : " + idEtudiant);
        }
        if (v.getEquipes().stream().anyMatch(e -> e.getEtudiantIds().contains(idEtudiant))) {
            throw new ConflictException("Étudiant déjà affecté dans cette version : " + idEtudiant);
        }
    }

    private VersionGroupes brouillon(VersionGroupes v) {
        if (v.getStatut() != StatutVersion.BROUILLON) throw new ConflictException("Version non modifiable (historique)");
        return v;
    }

    private VersionGroupes version(UUID id) {
        return versions.findById(id).orElseThrow(() -> new NotFoundException("Version introuvable : " + id));
    }

    private Equipe equipe(UUID id) {
        return equipes.findById(id).orElseThrow(() -> new NotFoundException("Équipe introuvable : " + id));
    }

    private Affectation affectation(UUID id) {
        return affectations.findById(id).orElseThrow(() -> new NotFoundException("Affectation introuvable : " + id));
    }
}