package tn.esprit.skillexchange.service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.skillexchange.entity.*;
import tn.esprit.skillexchange.enums.StatutQuiz;
import tn.esprit.skillexchange.repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class QuizService {
    private final QuizRepository quizRepository;
    private final QuestionQuizRepository questionRepository;
    private final QuestionGenerator generator;

    // one quiz per student, on the skill that student learned
    public void genererPour(SessionEchange session) {
        if (quizRepository.countBySessionId(session.getId()) > 0) return;
        creer(session, session.getAppariement().getDemandeA());
        creer(session, session.getAppariement().getDemandeB());
    }

    private void creer(SessionEchange session, DemandeCompetence demande) {
        Quiz quiz = new Quiz();
        quiz.setSession(session);
        quiz.setIdEtudiant(demande.getIdEtudiant());
        quiz.setCompetenceTestee(demande.getCompetenceRecherchee());
        quiz.setScoreMinimum(70);   // pass mark in %
        quiz.setStatut(StatutQuiz.A_PASSER);
        int actuel = demande.getNiveauActuel() == null ? 0 : demande.getNiveauActuel();
        quiz.setNiveauVise(actuel + 1);
        quizRepository.save(quiz);
        generator.generer(quiz);
    }

    public List<Quiz> findAll() {
        return quizRepository.findAll();
    }

    public QuestionQuiz ajouterQuestion(Long idQuiz, QuestionQuiz question) {
        question.setId(null);
        question.setQuiz(trouver(idQuiz));
        return questionRepository.save(question);
    }

    // sorted, so answers line up with questions
    public List<QuestionQuiz> questions(Long idQuiz) {
        return questionRepository.findByQuizId(idQuiz).stream()
                .sorted(Comparator.comparing(QuestionQuiz::getId))
                .toList();
    }

    public Quiz passer(Long idQuiz, List<Integer> reponses) {
        Quiz quiz = trouver(idQuiz);
        List<QuestionQuiz> questions = questions(idQuiz);
        if (quiz.getStatut() != StatutQuiz.A_PASSER || questions.isEmpty()
                || reponses.size() != questions.size()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Quiz cannot be submitted");
        }
        int bonnes = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (reponses.get(i) == questions.get(i).getIndexBonneReponse()) bonnes++;
        }
        quiz.setScore(bonnes * 100 / questions.size());
        quiz.setStatut(quiz.getScore() >= quiz.getScoreMinimum()
                ? StatutQuiz.VALIDE : StatutQuiz.ECHOUE);
        quiz.setDatePassage(LocalDateTime.now());
        quiz.setReponses(new ArrayList<>(reponses));
        return quiz;
    }

    private Quiz trouver(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }// generates questions only if the quiz has none
    public void genererQuestions(Long idQuiz) {
        Quiz quiz = trouver(idQuiz);
        if (quiz.getStatut() == StatutQuiz.A_PASSER && questions(idQuiz).isEmpty()) {
            generator.generer(quiz);
        }
    }
    public record Ligne(String enonce, List<String> options, Integer choix, int bonne) {}

    public List<Ligne> correction(Long id, UUID etudiant) {
        Quiz quiz = trouver(id);
        if (!quiz.getIdEtudiant().equals(etudiant))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your quiz");
        if (quiz.getStatut() == StatutQuiz.A_PASSER)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pass the quiz first");

        List<QuestionQuiz> questions = questions(id);
        List<Ligne> lignes = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            QuestionQuiz q = questions.get(i);
            Integer choix = i < quiz.getReponses().size() ? quiz.getReponses().get(i) : null;
            lignes.add(new Ligne(q.getEnonce(), List.copyOf(q.getOptions()),
                    choix, q.getIndexBonneReponse()));
        }
        return lignes;
    }

}
