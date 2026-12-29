package tn.esprit.skillexchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.skillexchange.entity.*;
import tn.esprit.skillexchange.enums.*;
import tn.esprit.skillexchange.repository.*;

import java.time.LocalDateTime;
import java.util.List;   // NEW
import java.util.UUID;

@Service
@RequiredArgsConstructor   // injects the repositories
@Transactional
public class AppariementService {

    private final AppariementRepository appariementRepository;
    private final DemandeCompetenceRepository demandeRepository;

    // NEW: used by the frontend to show the matches
    public List<Appariement> findAll() {
        return appariementRepository.findAll();
    }

    // A wants what B offers AND B wants what A offers
    public void chercherPartenaire(DemandeCompetence nouvelle) {
        demandeRepository.findByStatut(StatutDemande.OUVERTE).stream()
                .filter(a -> !a.getIdEtudiant().equals(nouvelle.getIdEtudiant()))
                .filter(a -> same(nouvelle.getCompetenceRecherchee(), a.getCompetenceProposee())
                        && same(a.getCompetenceRecherchee(), nouvelle.getCompetenceProposee()))
                .findFirst()
                .ifPresent(a -> creer(nouvelle, a));
    }

    // ignores capitals and extra spaces
    private boolean same(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private void creer(DemandeCompetence a, DemandeCompetence b) {
        Appariement app = new Appariement();
        app.setDemandeA(a);
        app.setDemandeB(b);
        app.setScoreCompatibilite(100.0);
        app.setStatut(StatutAppariement.PROPOSE);
        app.setDateAppariement(LocalDateTime.now());
        appariementRepository.save(app);
        a.setStatut(StatutDemande.APPARIEE);   // no double matching
        b.setStatut(StatutDemande.APPARIEE);
    }

    public Appariement repondre(Long id, UUID idEtudiant, boolean accepte) {
        Appariement app = appariementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!app.concerne(idEtudiant))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your match");
        if (app.getStatut() != StatutAppariement.PROPOSE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already answered");
        if (!accepte) {
            app.setStatut(StatutAppariement.REFUSE);
            app.getDemandeA().setStatut(StatutDemande.OUVERTE);
            app.getDemandeB().setStatut(StatutDemande.OUVERTE);
            return app;
        }
        if (app.getDemandeA().getIdEtudiant().equals(idEtudiant)) app.setAccepteA(true);
        else app.setAccepteB(true);
        if (Boolean.TRUE.equals(app.getAccepteA()) && Boolean.TRUE.equals(app.getAccepteB()))
            app.setStatut(StatutAppariement.CONFIRME);
        return app;
    }
}