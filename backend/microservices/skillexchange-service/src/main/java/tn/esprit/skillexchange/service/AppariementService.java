
package tn.esprit.skillexchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.skillexchange.entity.*;
import tn.esprit.skillexchange.enums.*;
import tn.esprit.skillexchange.repository.*;
import tn.esprit.skillexchange.messaging.AffectationsConsumer;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AppariementService {

    private final AppariementRepository appariementRepository;
    private final DemandeCompetenceRepository demandeRepository;
    private final AffectationsConsumer teams;
    // Find all matches
    public List<Appariement> findAll() {
        return appariementRepository.findAll();
    }

    // Search for the best compatible partner
    public void chercherPartenaire(DemandeCompetence nouvelle) {

        demandeRepository.findByStatut(StatutDemande.OUVERTE).stream()

                .filter(a -> !a.getIdEtudiant().equals(nouvelle.getIdEtudiant()))

                .filter(a -> same(nouvelle.getCompetenceRecherchee(), a.getCompetenceProposee())
                        && same(a.getCompetenceRecherchee(), nouvelle.getCompetenceProposee()))

                .filter(a -> score(nouvelle, a) > 0)

                .max(Comparator
                        .<DemandeCompetence, Boolean>comparing(a ->
                                teams.sameTeam(nouvelle.getIdEtudiant(), a.getIdEtudiant()))
                        .thenComparingDouble(a -> score(nouvelle, a)))

                .ifPresent(a -> creer(nouvelle, a));
    }

    // Compare skills ignoring capitals and extra spaces
    private boolean same(String a, String b) {
        return a != null && b != null
                && a.trim().equalsIgnoreCase(b.trim());
    }

    // Calculate compatibility score between two students
    private double score(DemandeCompetence a, DemandeCompetence b) {

        double x = sens(b.getNiveauPropose(), a);   // b teaches a
        double y = sens(a.getNiveauPropose(), b);   // a teaches b

        return (x == 0 || y == 0) ? 0 : (x + y) / 2;
    }

    // Calculate compatibility in one direction
    private double sens(int niveauProf, DemandeCompetence eleve) {

        int actuel = eleve.getNiveauActuel() == null
                ? 0 : eleve.getNiveauActuel();

        int ecart = niveauProf - actuel;

        return ecart <= 0 ? 0 : 100 - 20 * Math.abs(ecart - 2);
    }

    // Create the match
    private void creer(DemandeCompetence a, DemandeCompetence b) {

        Appariement app = new Appariement();

        app.setDemandeA(a);
        app.setDemandeB(b);

        app.setScoreCompatibilite(score(a, b));

        app.setStatut(StatutAppariement.PROPOSE);
        app.setDateAppariement(LocalDateTime.now());

        appariementRepository.save(app);

        // Prevent double matching
        a.setStatut(StatutDemande.APPARIEE);
        b.setStatut(StatutDemande.APPARIEE);
    }

    // Student accepts or refuses a match
    public Appariement repondre(Long id, UUID idEtudiant, boolean accepte) {

        Appariement app = appariementRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!app.concerne(idEtudiant))
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Not your match");

        if (app.getStatut() != StatutAppariement.PROPOSE)
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Already answered");

        if (!accepte) {

            app.setStatut(StatutAppariement.REFUSE);

            app.getDemandeA().setStatut(StatutDemande.OUVERTE);
            app.getDemandeB().setStatut(StatutDemande.OUVERTE);

            return app;
        }

        if (app.getDemandeA().getIdEtudiant().equals(idEtudiant))
            app.setAccepteA(true);
        else
            app.setAccepteB(true);

        if (Boolean.TRUE.equals(app.getAccepteA())
                && Boolean.TRUE.equals(app.getAccepteB())) {

            app.setStatut(StatutAppariement.CONFIRME);
        }

        return app;
    }
}
