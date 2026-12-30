package com.teamify.profiling_service.consumer;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.teamify.profiling_service.dto.PointsEvent;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class PointsConsumer {

    private final ObjectMapper objectMapper;

    public PointsConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "pointsQueue")
    public void recevoirPoints(Message message) {

        try {
            PointsEvent event = objectMapper.readValue(
                    message.getBody(),
                    PointsEvent.class
            );

            System.out.println("================================");
            System.out.println("MESSAGE RECU DE GAMIFICATION");
            System.out.println("Transaction : " + event.transactionId());
            System.out.println("Etudiant : " + event.studentId());
            System.out.println("Points : " + event.points());
            System.out.println("Motif : " + event.motif());
            System.out.println("================================");

        } catch (Exception e) {
            System.err.println("Erreur lors de la réception : " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}