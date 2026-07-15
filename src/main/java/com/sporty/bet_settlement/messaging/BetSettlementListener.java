package com.sporty.bet_settlement.messaging;

import com.sporty.bet_settlement.model.dto.BetSettlement;
import com.sporty.bet_settlement.service.BetSettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * RocketMQ listener consuming bet settlements and applying them to the bets.
 *
 * <p>The container connects to the RocketMQ broker at startup, so the listener can be turned off
 * (e.g. in tests without a broker) with {@code app.rocketmq.consumer.enabled=false}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(value = "app.rocketmq.consumer.enabled", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${app.rocketmq.topics.bet-settlements}", consumerGroup = "bet-settlement")
public class BetSettlementListener implements RocketMQListener<BetSettlement> {

    private final BetSettlementService betSettlementService;

    /**
     * Applies the consumed settlement to its bet.
     *
     * @param betSettlement the consumed settlement
     */
    @Override
    public void onMessage(BetSettlement betSettlement) {
        log.info("Consumed bet settlement: {}", betSettlement);
        betSettlementService.settleBet(betSettlement);
    }
}
