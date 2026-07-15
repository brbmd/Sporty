package com.sporty.bet_settlement.messaging;

import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.model.enums.MessageSource;
import com.sporty.bet_settlement.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Audit consumer of the Kafka event-outcomes topic.
 *
 * <p>Subscribes with its own consumer group, so every published message is delivered here
 * independently of the settlement listener (the equivalent of an Azure Service Bus audit
 * subscription with a {@code 1=1} filter) and persisted to the audit table.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaAuditListener {

    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    /**
     * Persists an audit record for a consumed event outcome.
     *
     * @param record the consumed record with its topic, partition and payload
     */
    @KafkaListener(topics = "${app.kafka.topics.event-outcomes}", groupId = "bet-settlement-audit")
    public void onEventOutcome(ConsumerRecord<String, EventOutcomeMessage> record) {
        auditService.record(MessageSource.KAFKA, record.topic(), record.partition(),
                objectMapper.writeValueAsString(record.value()));
    }
}
