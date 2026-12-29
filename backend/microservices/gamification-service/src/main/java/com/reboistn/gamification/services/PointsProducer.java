/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.amqp.rabbit.core.RabbitTemplate
 *  org.springframework.stereotype.Service
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.dto.PointsEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class PointsProducer {
    private final RabbitTemplate rabbitTemplate;

    public PointsProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerPoints(PointsEvent event) {
        this.rabbitTemplate.convertAndSend("pointsQueue", (Object)event);
        System.out.println("Message envoy\u00e9 : " + String.valueOf(event));
    }
}

