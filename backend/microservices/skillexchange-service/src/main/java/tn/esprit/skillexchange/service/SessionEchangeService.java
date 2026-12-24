package tn.esprit.skillexchange.service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.skillexchange.entity.*;
import tn.esprit.skillexchange.enums.*;
import tn.esprit.skillexchange.repository.*;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SessionEchangeService {
    private final SessionEchangeRepository sessionRepository;
    private final AppariementRepository appariementRepository;
    private final QuizService quizService;
    public SessionEchange planifier(Long idAppariement, SessionEchange session) {
        Appariement app = appariementRepository.findById(idAppariement)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (app.getStatut() != StatutAppariement.CONFIRME) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Match not confirmed");
        }
        session.setId(null);
        session.setAppariement(app);
        session.setStatut(StatutSession.PROGRAMMEE);
        return sessionRepository.save(session);
    }

    public List<SessionEchange> findAll() {
        return sessionRepository.findAll();
    }

    // the session happened: both demandes are now closed
    public SessionEchange terminer(Long id) {
        SessionEchange s = programmee(id);
        s.setStatut(StatutSession.TERMINEE);
        s.getAppariement().getDemandeA().setStatut(StatutDemande.CLOTUREE);
        s.getAppariement().getDemandeB().setStatut(StatutDemande.CLOTUREE);
        quizService.genererPour(s);
        return s;   // the quiz generation will be added here in part 3
    }

    public SessionEchange annuler(Long id) {
        SessionEchange s = programmee(id);
        s.setStatut(StatutSession.ANNULEE);
        return s;
    }

    // only a planned session can be completed or cancelled
    private SessionEchange programmee(Long id) {
        SessionEchange s = sessionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (s.getStatut() != StatutSession.PROGRAMMEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session already closed");
        }
        return s;
    }

}
