package tn.esprit.skillexchange.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.skillexchange.entity.SessionEchange;
import tn.esprit.skillexchange.enums.StatutSession;

import java.util.List;

public interface SessionEchangeRepository extends JpaRepository<SessionEchange,Long> {
    // all sessions of one match
    List<SessionEchange> findByAppariementId(Long idAppariement);
    boolean existsByAppariementIdAndStatutIn(Long idAppariement, List<StatutSession> statuts);
}
