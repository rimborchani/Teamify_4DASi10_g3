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
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SessionEchangeService {
    private final SessionEchangeRepository sessionRepository;
    private final AppariementRepository appariementRepository;
    private final QuizService quizService;


    public List<SessionEchange> findAll() {
        return sessionRepository.findAll();
    }
    public SessionEchange planifier(Long idApp, UUID moi, SessionEchange session) {
        Appariement app = appariementRepository.findById(idApp)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        verifier(app, moi);
        if (app.getStatut() != StatutAppariement.CONFIRME)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Match not confirmed");
        if (session.getDateProgrammee() == null
                || session.getDateProgrammee().isBefore(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a future date");
        if (sessionRepository.existsByAppariementIdAndStatutIn(idApp, List.of(
                StatutSession.PROPOSEE, StatutSession.PROGRAMMEE, StatutSession.TERMINEE)))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A session already exists");
        session.setId(null);
        session.setAppariement(app);
        session.setProposePar(moi);
        session.setStatut(StatutSession.PROPOSEE);
        return sessionRepository.save(session);
    }

    public SessionEchange accepter(Long id, UUID moi) {
        SessionEchange s = trouver(id, moi);
        if (s.getStatut() != StatutSession.PROPOSEE || moi.equals(s.getProposePar()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nothing for you to accept");
        s.setStatut(StatutSession.PROGRAMMEE);
        if (s.getDateProgrammee().isBefore(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Date already passed, change it first");
        return s;
    }

    public SessionEchange terminer(Long id, UUID moi) {
        SessionEchange s = trouver(id, moi);
        if (s.getStatut() != StatutSession.PROGRAMMEE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session not scheduled");
        s.setStatut(StatutSession.TERMINEE);
        if (s.getDateProgrammee().isAfter(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session has not taken place yet");
        s.getAppariement().getDemandeA().setStatut(StatutDemande.CLOTUREE);
        s.getAppariement().getDemandeB().setStatut(StatutDemande.CLOTUREE);
        quizService.genererPour(s);
        return s;
    }
    // a new date must be accepted again by the partner
    public SessionEchange modifier(Long id, UUID moi, SessionEchange modification) {
        SessionEchange s = trouver(id, moi);
        if (s.getStatut() != StatutSession.PROPOSEE && s.getStatut() != StatutSession.PROGRAMMEE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session already closed");
        if (modification.getDateProgrammee() == null
                || modification.getDateProgrammee().isBefore(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a future date");
        s.setDateProgrammee(modification.getDateProgrammee());
        s.setProposePar(moi);
        s.setStatut(StatutSession.PROPOSEE);
        return s;
    }

    // only a cancelled session can be deleted: it has no quiz attached
    public void supprimer(Long id, UUID moi) {
        SessionEchange s = trouver(id, moi);
        if (s.getStatut() != StatutSession.ANNULEE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cancel the session first");
        sessionRepository.delete(s);
    }

    // refuse, withdraw or cancel
    public SessionEchange annuler(Long id, UUID moi) {
        SessionEchange s = trouver(id, moi);
        if (s.getStatut() != StatutSession.PROPOSEE && s.getStatut() != StatutSession.PROGRAMMEE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session already closed");
        s.setStatut(StatutSession.ANNULEE);
        return s;
    }

    private SessionEchange trouver(Long id, UUID moi) {
        SessionEchange s = sessionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        verifier(s.getAppariement(), moi);
        return s;
    }

    private void verifier(Appariement app, UUID moi) {
        if (!app.concerne(moi))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your match");
    }


}
