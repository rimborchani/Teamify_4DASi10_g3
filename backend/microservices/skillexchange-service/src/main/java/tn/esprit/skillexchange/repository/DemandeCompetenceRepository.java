package tn.esprit.skillexchange.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.skillexchange.entity.DemandeCompetence;
import tn.esprit.skillexchange.enums.StatutDemande;

import java.util.List;
import java.util.UUID;
public interface DemandeCompetenceRepository extends JpaRepository<DemandeCompetence, Long> {
    // all requests of one student
    List<DemandeCompetence> findByIdEtudiant(UUID idEtudiant);
    List<DemandeCompetence> findByStatut(StatutDemande statut);

}
