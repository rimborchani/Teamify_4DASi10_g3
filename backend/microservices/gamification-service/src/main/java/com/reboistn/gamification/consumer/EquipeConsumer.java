package com.reboistn.gamification.consumer;

import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EquipeConsumer {

    @RabbitListener(queuesToDeclare = @Queue(value = "gamificationQueue", durable = "true"))
    public void recevoir(String message) {
        System.out.println("NOUVELLE NOTIFICATION : " + message);
    }
}