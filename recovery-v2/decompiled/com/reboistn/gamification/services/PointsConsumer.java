/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.amqp.rabbit.annotation.RabbitListener
 *  org.springframework.stereotype.Service
 */
package com.reboistn.gamification.services;

import com.reboistn.gamification.dto.PointsEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class PointsConsumer {
    @RabbitListener(queues={"pointsQueue"})
    public void recevoirPoints(PointsEvent event) {
        System.out.println("========== MESSAGE RECU ==========");
        System.out.println("ID transaction : " + event.transactionId());
        System.out.println("ID \u00e9tudiant : " + event.studentId());
        System.out.println("Points : " + event.points());
        System.out.println("Motif : " + event.motif());
        System.out.println("=================================");
    }
}

