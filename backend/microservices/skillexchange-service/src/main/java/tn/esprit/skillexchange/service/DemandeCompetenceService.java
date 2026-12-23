package tn.esprit.skillexchange.service;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.skillexchange.entity.DemandeCompetence;
import tn.esprit.skillexchange.enums.StatutDemande;
import tn.esprit.skillexchange.repository.DemandeCompetenceRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DemandeCompetenceService {

    private final DemandeCompetenceRepository repository;
    private final AppariementService appariementService;

    public DemandeCompetence create(DemandeCompetence demande) {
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

}
