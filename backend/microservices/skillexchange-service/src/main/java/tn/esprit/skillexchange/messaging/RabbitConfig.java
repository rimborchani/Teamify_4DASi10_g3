package tn.esprit.skillexchange.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.*;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "studentplatform.events";
    public static final String QUIZ_TERMINE_KEY = "quiz.termine";

    @Bean
    public TopicExchange eventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);   // durable
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper mapper) {
        return new Jackson2JsonMessageConverter(mapper);
    }
    @Bean
    public Queue gamificationQueue() {
        return new Queue("gamification.quiz-termine", true);
    }

    @Bean
    public Binding gamificationBinding() {
        return BindingBuilder.bind(gamificationQueue())
                .to(eventsExchange()).with(QUIZ_TERMINE_KEY);
    }
}