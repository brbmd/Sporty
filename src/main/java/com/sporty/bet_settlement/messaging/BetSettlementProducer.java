package com.sporty.bet_settlement.messaging;

import com.sporty.bet_settlement.model.dto.BetSettlement;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * RocketMQ producer publishing bet settlements.
 *
 * <p>The topic name is taken from the {@code BET_SETTLEMENTS_TOPIC} environment variable (property
 * {@code app.rocketmq.topics.bet-settlements}) and falls back to {@code bet-settlements}.
 */
@Slf4j
@Component
public class BetSettlementProducer {

    private final String topic;
    private final RocketMQTemplate rocketMQTemplate;

    public BetSettlementProducer(
            @Value("${app.rocketmq.topics.bet-settlements}") String topic,
            RocketMQTemplate rocketMQTemplate) {
        this.topic = topic;
        this.rocketMQTemplate = rocketMQTemplate;
    }

    /**
     * Publishes the settlement of a single bet, to be applied by the settlements listener.
     *
     * @param betSettlement the settlement to publish
     */
    public void publish(BetSettlement betSettlement) {
        log.info("Publishing to {}: {}", topic, betSettlement);
        rocketMQTemplate.convertAndSend(topic, betSettlement);
    }
}
