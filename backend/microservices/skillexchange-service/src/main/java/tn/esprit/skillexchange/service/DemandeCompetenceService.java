package tn.esprit.skillexchange.service;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.skillexchange.client.CompetenceDto;
import tn.esprit.skillexchange.client.ProfilingClient;
import tn.esprit.skillexchange.entity.DemandeCompetence;
import tn.esprit.skillexchange.enums.StatutDemande;
import tn.esprit.skillexchange.repository.DemandeCompetenceRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DemandeCompetenceService {

    private final DemandeCompetenceRepository repository;
    private final AppariementService appariementService;
    private final ProfilingClient profilingClient;
    private int niveauDe(List<CompetenceDto> liste, String nom) {
        return liste.stream()
                .filter(c -> c.nom().trim().equalsIgnoreCase(nom.trim()))
                .mapToInt(CompetenceDto::niveau)
                .findFirst().orElse(0);
    }
    public DemandeCompetence create(DemandeCompetence demande) {

        verifierEtudiant(demande.getIdEtudiant());

        String veut = demande.getCompetenceRecherchee();
        String offre = demande.getCompetenceProposee();

        // 1. Check that both skills are provided and different
        if (veut == null || offre == null || veut.equalsIgnoreCase(offre)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Choose two different skills"
            );
        }

        // 2. Retrieve student's skills from Profiling Service
        List<CompetenceDto> mes = profilingClient.competences(demande.getIdEtudiant());

        // 3. Get skill levels
        int offert = niveauDe(mes, offre);
        int actuel = niveauDe(mes, veut);

        // 4. Check that offered skill exists in student's profile
        if (offert == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Offered skill is not in your profile"
            );
        }

        // 5. Check that student has not already mastered the requested skill
        if (actuel >= 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You already master this skill"
            );
        }

        // 6. Set skill levels
        demande.setNiveauPropose(offert);
        demande.setNiveauActuel(actuel);

        // 7. Check if an active request already exists
        if (repository.findByIdEtudiant(demande.getIdEtudiant()).stream().anyMatch(d ->
                (d.getStatut() == StatutDemande.OUVERTE ||
                        d.getStatut() == StatutDemande.APPARIEE)
                        && d.getCompetenceRecherchee().equalsIgnoreCase(veut))) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Demande already exists"
            );
        }

        // 8. Prepare new request
        demande.setId(null);
        demande.setStatut(StatutDemande.OUVERTE);
        demande.setDateCreation(LocalDateTime.now());

        // 9. Save request
        DemandeCompetence saved = repository.save(demande);

        // 10. Immediately search for a matching partner
        appariementService.chercherPartenaire(saved);

        return saved;
    }

    public List<DemandeCompetence> findAll() {
        return repository.findAll();
    }
    private void verifierEtudiant(UUID id) {
        try {
            profilingClient.findById(id);
        } catch (FeignException.NotFound e) {      // unknown student
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        } catch (FeignException e) {
            e.printStackTrace();
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Profiling unavailable: " + e.getMessage()
            );
        }
    }

}
