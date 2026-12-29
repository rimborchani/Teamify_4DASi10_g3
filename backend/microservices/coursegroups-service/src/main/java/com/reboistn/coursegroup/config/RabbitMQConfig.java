
package com.reboistn.coursegroup.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "teamify.events";
    public static final String CLE = "groupes.generes";
    public static final String QUEUE = "course.groupes-generes";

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

    @Bean
    public TopicExchange teamifyEvents() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue groupesGeneresQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding groupesGeneresBinding(
            Queue groupesGeneresQueue,
            TopicExchange teamifyEvents) {
        return BindingBuilder.bind(groupesGeneresQueue)
                .to(teamifyEvents)
                .with(CLE);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
