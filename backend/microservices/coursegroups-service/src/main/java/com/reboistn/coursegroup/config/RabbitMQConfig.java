package com.reboistn.coursegroup.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String GROUPES_QUEUE = "groupesQueue";
    public static final String GAMIFICATION_QUEUE = "gamificationQueue";

    @Bean
    public Queue groupesQueue() {
        return new Queue(GROUPES_QUEUE, true);
    }

    @Bean
    public Queue gamificationQueue() {
        return new Queue(GAMIFICATION_QUEUE, true);
    }
}