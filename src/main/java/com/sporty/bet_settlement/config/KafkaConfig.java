package com.sporty.bet_settlement.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

/** Kafka topics and listener error handling. */
@Configuration
public class KafkaConfig {

    /**
     * Declares the event-outcomes topic so it exists before the first send, instead of relying on
     * broker-side auto-creation.
     *
     * @param topic the configured topic name
     * @return the topic definition provisioned by {@code KafkaAdmin} at startup
     */
    @Bean
    public NewTopic eventOutcomesTopic(@Value("${app.kafka.topics.event-outcomes}") String topic) {
        return TopicBuilder.name(topic).build();
    }

    /**
     * Declares the dead-letter topic the error handler publishes exhausted records to.
     *
     * <p>The {@link DeadLetterPublishingRecoverer} sends a dead-lettered record to the same
     * partition number it came from, so this topic must have at least as many partitions as the
     * source topic — keep the two in sync if partition counts are ever customized.
     *
     * @param topic the configured source topic name
     * @return the dead-letter topic definition provisioned by {@code KafkaAdmin} at startup
     */
    @Bean
    public NewTopic eventOutcomesDltTopic(@Value("${app.kafka.topics.event-outcomes}") String topic) {
        return TopicBuilder.name(topic + ".DLT").build();
    }

    /**
     * Retries failed records with exponential backoff and dead-letters them once exhausted.
     *
     * <p>Records that still fail after the retries (or fail permanently, e.g. deserialization
     * errors surfaced by {@code ErrorHandlingDeserializer}) are published to the
     * {@code <topic>.DLT} dead-letter topic by the {@link DeadLetterPublishingRecoverer}.
     * Spring Boot wires this handler into the default listener container factory automatically.
     *
     * @param kafkaTemplate template used to publish dead-lettered records
     * @return the error handler applied to all Kafka listeners
     */
    @Bean
    public CommonErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(3);
        backOff.setInitialInterval(1_000L);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(10_000L);
        return new DefaultErrorHandler(recoverer, backOff);
    }
}
