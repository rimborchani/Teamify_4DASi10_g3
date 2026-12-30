package tn.esprit.skillexchange.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.skillexchange.entity.*;
import tn.esprit.skillexchange.messaging.QuizEventPublisher;
import tn.esprit.skillexchange.service.QuizService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/skills/quiz")
@RequiredArgsConstructor
public class QuizController {
    private final QuizEventPublisher publisher;
    private final QuizService service;

    // what the student sees: no correct answer
    public record QuestionView(Long id, String enonce, List<String> options) {}

    @GetMapping
    public List<Quiz> findAll() {
        return service.findAll();
    }

    @PostMapping("/{id}/questions")
    public Long ajouter(@PathVariable Long id, @RequestBody QuestionQuiz question) {
        return service.ajouterQuestion(id, question).getId();
    }

    @GetMapping("/{id}/questions")
    public List<QuestionView> questions(@PathVariable Long id) {
        return service.questions(id).stream()
                .map(q -> new QuestionView(q.getId(), q.getEnonce(), q.getOptions()))
                .toList();
    }

    @PostMapping("/{id}/passer")
    public Quiz passer(@PathVariable Long id, @RequestBody List<Integer> reponses) {
        Quiz quiz = service.passer(id, reponses);   // saved first
        publisher.publishQuizTermine(quiz);         // then announced
        return quiz;
    }
    @PostMapping("/{id}/generer")
    public void generer(@PathVariable Long id) {
        service.genererQuestions(id);
    }
    @GetMapping("/{id}/correction")
    public List<QuizService.Ligne> correction(@PathVariable Long id, @RequestParam UUID etudiant) {
        return service.correction(id, etudiant);
    }
}
