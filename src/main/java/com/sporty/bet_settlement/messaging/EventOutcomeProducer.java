package com.sporty.bet_settlement.messaging;

import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka producer publishing event outcomes.
 *
 * <p>The topic name is taken from the {@code EVENT_OUTCOMES_TOPIC} environment variable (property
 * {@code app.kafka.topics.event-outcomes}) and falls back to {@code event-outcomes}.
 */
@Slf4j
@Component
public class EventOutcomeProducer {

    private final String topic;
    private final KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate;

    public EventOutcomeProducer(
            @Value("${app.kafka.topics.event-outcomes}") String topic,
            KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate) {
        this.topic = topic;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publishes an event outcome, keyed by event id so outcomes of one event stay ordered.
     *
     * @param message the outcome to publish
     */
    public void publish(EventOutcomeMessage message) {
        kafkaTemplate.send(topic, String.valueOf(message.eventId()), message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish outcome for event {}",
                                message.eventId(), ex);
                    } else {
                        log.info("Published outcome for event {} to {}-{}@{}",
                                message.eventId(),
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
