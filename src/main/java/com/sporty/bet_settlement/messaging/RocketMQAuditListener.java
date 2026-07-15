package com.sporty.bet_settlement.messaging;

import com.sporty.bet_settlement.model.enums.MessageSource;
import com.sporty.bet_settlement.service.AuditService;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Audit consumer of the RocketMQ bet-settlements topic.
 *
 * <p>Subscribes with its own consumer group, so every published message is delivered here
 * independently of the settlement listener (the equivalent of an Azure Service Bus audit
 * subscription with a {@code 1=1} filter) and persisted to the audit table.
 *
 * <p>Like the settlement listener, the container connects to the broker at startup, so it is
 * disabled together with {@code app.rocketmq.consumer.enabled=false}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(value = "app.rocketmq.consumer.enabled", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${app.rocketmq.topics.bet-settlements}", consumerGroup = "bet-settlement-audit")
public class RocketMQAuditListener implements RocketMQListener<MessageExt> {

    private final AuditService auditService;

    /**
     * Persists an audit record for a consumed bet settlement.
     *
     * @param message the raw consumed message with its topic, queue and body
     */
    @Override
    public void onMessage(MessageExt message) {
        auditService.record(MessageSource.ROCKETMQ, message.getTopic(), message.getQueueId(),
                new String(message.getBody(), StandardCharsets.UTF_8));
    }
}
