
package tn.esprit.ms5.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import tn.esprit.ms5.entity.Rapport;

@Component
public class ReportEventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(ReportEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public ReportEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;

        // Publisher confirm
        this.rabbitTemplate.setConfirmCallback((correlation, ack, cause) -> {
            String id = correlation != null
                    ? correlation.getId()
                    : "?";

            if (ack) {
                log.info("RabbitMQ confirmed event {}", id);
            } else {
                log.error("RabbitMQ did not confirm event {}: {}", id, cause);
            }
        });

        // Publisher return
        this.rabbitTemplate.setReturnsCallback(returned ->
                log.warn(
                        "Unroutable event: routing key={}, reason={}",
                        returned.getRoutingKey(),
                        returned.getReplyText()
                )
        );
    }

    public void publishReportAssigned(Rapport rapport) {

        ReportAssignedEvent event = ReportAssignedEvent.of(rapport);

        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.EXCHANGE,
                    RabbitConfig.REPORT_ASSIGNED_KEY,
                    event,
                    message -> {
                        message.getMessageProperties()
                                .setMessageId(event.eventId());

                        message.getMessageProperties()
                                .setType(event.eventType());

                        return message;
                    },
                    new CorrelationData(event.eventId())
            );

            log.info(
                    "Published event {} for report {} (eventId={})",
                    event.eventType(),
                    event.reportId(),
                    event.eventId()
            );

        } catch (AmqpException ex) {
            log.error(
                    "Failed to publish event for report {}: {}",
                    rapport.getIdReport(),
                    ex.getMessage()
            );
        }
    }
}
