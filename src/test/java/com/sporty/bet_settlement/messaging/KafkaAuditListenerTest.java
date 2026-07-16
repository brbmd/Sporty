package com.sporty.bet_settlement.messaging;

import static org.mockito.Mockito.verify;

import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.model.enums.MessageSource;
import com.sporty.bet_settlement.service.AuditService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("KafkaAuditListener")
class KafkaAuditListenerTest {

    @Mock
    private AuditService auditService;

    private final ObjectMapper objectMapper = JsonMapper.builder().build();

    private KafkaAuditListener listener;

    @BeforeEach
    void setUp() {
        listener = new KafkaAuditListener(auditService, objectMapper);
    }

    @Test
    @DisplayName("should record the consumed message with its topic, partition and JSON payload")
    void should_RecordAudit_When_OutcomeIsConsumed() {
        EventOutcomeMessage message = new EventOutcomeMessage(1L, "Arsenal vs Chelsea", 3L);
        ConsumerRecord<String, EventOutcomeMessage> record =
                new ConsumerRecord<>("event-outcomes", 4, 0L, "1", message);

        listener.onEventOutcome(record);

        verify(auditService).record(MessageSource.KAFKA, "event-outcomes", 4,
                objectMapper.writeValueAsString(message));
    }
}
