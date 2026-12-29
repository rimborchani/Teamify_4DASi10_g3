package tn.esprit.skillexchange.service;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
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

    public DemandeCompetence create(DemandeCompetence demande) {
        verifierEtudiant(demande.getIdEtudiant());
        String veut = demande.getCompetenceRecherchee();
        String offre = demande.getCompetenceProposee();
        if (veut == null || offre == null || veut.equalsIgnoreCase(offre))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose two different skills");
        if (repository.findByIdEtudiant(demande.getIdEtudiant()).stream().anyMatch(d ->
                (d.getStatut() == StatutDemande.OUVERTE || d.getStatut() == StatutDemande.APPARIEE)
                        && d.getCompetenceRecherchee().equalsIgnoreCase(veut)))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Demande already exists");

        demande.setId(null);
        demande.setStatut(StatutDemande.OUVERTE);
        demande.setDateCreation(LocalDateTime.now());
        DemandeCompetence saved = repository.save(demande);
        appariementService.chercherPartenaire(saved);   // try to match now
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
