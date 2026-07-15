package com.sporty.bet_settlement.service;

import com.sporty.bet_settlement.model.enums.MessageSource;

@FunctionalInterface
public interface AuditService {

    /**
     * Records a published message.
     *
     * @param source    messaging system the message was captured from
     * @param topic     topic the message was published to
     * @param partition partition (Kafka) or queue (RocketMQ) the message landed on
     * @param details   the whole message payload
     */
    void record(MessageSource source, String topic, Integer partition, String details);
}
