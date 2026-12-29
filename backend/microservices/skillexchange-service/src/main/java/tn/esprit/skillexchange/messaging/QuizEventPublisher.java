package tn.esprit.skillexchange.messaging;

import org.slf4j.*;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tn.esprit.skillexchange.entity.Quiz;

@Component
public class QuizEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(QuizEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public QuizEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        rabbitTemplate.setConfirmCallback((correlation, ack, cause) -> {
            if (ack) log.debug("RabbitMQ confirmed the event");
            else log.error("RabbitMQ did NOT confirm: {}", cause);
        });
        rabbitTemplate.setReturnsCallback(returned ->
                log.warn("No queue for '{}': {}",
                        returned.getRoutingKey(), returned.getReplyText()));
    }

    public void publishQuizTermine(Quiz quiz) {
        QuizTermineEvent event = QuizTermineEvent.of(quiz);
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE,
                    RabbitConfig.QUIZ_TERMINE_KEY, event,
                    message -> {
                        message.getMessageProperties().setMessageId(event.eventId());
                        message.getMessageProperties().setType(event.eventType());
                        return message;
                    },
                    new CorrelationData(event.eventId()));
            log.info("QuizTermine published for quiz {}", quiz.getId());
        } catch (AmqpException e) {   // the score stays saved
            log.error("Could not publish quiz {}: {}", quiz.getId(), e.getMessage());
        }
    }
}