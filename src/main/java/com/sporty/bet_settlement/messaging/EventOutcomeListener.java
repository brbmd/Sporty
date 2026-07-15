package com.sporty.bet_settlement.messaging;

import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.service.BetSettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Kafka listener consuming event outcomes and triggering bet settlement. */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventOutcomeListener {

    private final BetSettlementService betSettlementService;

    /**
     * Settles all pending bets for the event market of the received outcome.
     *
     * @param message the consumed event outcome
     */
    @KafkaListener(topics = "${app.kafka.topics.event-outcomes}")
    public void onEventOutcome(EventOutcomeMessage message) {
        log.info("Consumed event outcome: {}", message);
        betSettlementService.publishBetSettlements(message);
    }
}
