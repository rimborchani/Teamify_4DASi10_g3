package com.reboistn.coursegroup.producer;

import com.reboistn.coursegroup.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class GroupesProducer {
    private final RabbitTemplate rabbitTemplate;

    public GroupesProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.GROUPES_QUEUE, message);
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
    public void envoyerEquipe(String message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.GAMIFICATION_QUEUE, message);
        System.out.println("Équipe envoyée à RabbitMQ : " + message);
    }

    public void envoyerAffectations(AffectationsEvent event) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "affectations.publiees", event);
    }
}