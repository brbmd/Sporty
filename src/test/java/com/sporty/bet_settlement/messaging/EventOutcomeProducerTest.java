package com.sporty.bet_settlement.messaging;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

@ExtendWith(MockitoExtension.class)
@DisplayName("EventOutcomeProducer")
class EventOutcomeProducerTest {

    private static final String TOPIC = "event-outcomes";

    @Mock
    private KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate;

    private EventOutcomeProducer producer;

    private CompletableFuture<SendResult<String, EventOutcomeMessage>> sendFuture;

    @BeforeEach
    void setUp() {
        producer = new EventOutcomeProducer(TOPIC, kafkaTemplate);
        sendFuture = new CompletableFuture<>();
        given(kafkaTemplate.send(anyString(), anyString(), any())).willReturn(sendFuture);
    }

    @Test
    @DisplayName("should send the message to the configured topic keyed by event id")
    void should_SendKeyedByEventId_When_Published() {
        EventOutcomeMessage message = new EventOutcomeMessage(1L, "Arsenal vs Chelsea", 3L);

        producer.publish(message);

        verify(kafkaTemplate).send(TOPIC, "1", message);
    }

    @Test
    @DisplayName("should complete without error when the broker acknowledges the send")
    void should_LogSuccess_When_SendSucceeds() {
        EventOutcomeMessage message = new EventOutcomeMessage(1L, "Arsenal vs Chelsea", 3L);
        producer.publish(message);

        SendResult<String, EventOutcomeMessage> result = new SendResult<>(
                new ProducerRecord<>(TOPIC, "1", message),
                new RecordMetadata(new TopicPartition(TOPIC, 0), 5L, 0, 0L, 0, 0));

        assertThatCode(() -> sendFuture.complete(result)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("should complete without error when the send fails")
    void should_LogError_When_SendFails() {
        producer.publish(new EventOutcomeMessage(1L, "Arsenal vs Chelsea", 3L));

        assertThatCode(() -> sendFuture.completeExceptionally(new RuntimeException("broker down")))
                .doesNotThrowAnyException();
    }
}
