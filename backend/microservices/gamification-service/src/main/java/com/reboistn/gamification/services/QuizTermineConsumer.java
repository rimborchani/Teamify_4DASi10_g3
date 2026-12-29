package com.reboistn.gamification.services;

import com.reboistn.gamification.dto.QuizTermineEvent;
import com.reboistn.gamification.entities.PointTransaction;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class QuizTermineConsumer {

    private final ipointtransaction pointTransactionService;

    public QuizTermineConsumer(ipointtransaction pointTransactionService) {
        this.pointTransactionService = pointTransactionService;
    }

    @RabbitListener(queues = "gamification.quiz-termine")
    public void onQuizTermine(QuizTermineEvent event) {
        PointTransaction tx = new PointTransaction();
        tx.setStudentId(event.idEtudiant().toString());
        tx.setPoints(event.score() != null ? event.score() : 0);
        tx.setMotif("Quiz terminé: " + event.competence());
        tx.setDateAttribution(LocalDateTime.now());
        pointTransactionService.create(tx);
        System.out.println("Quiz event reçu pour étudiant " + event.idEtudiant() + " score=" + event.score());
    }
}