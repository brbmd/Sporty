package com.sporty.bet_settlement.service;

import com.sporty.bet_settlement.model.dto.BetSettlement;
import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.model.enums.BetStatus;
import com.sporty.bet_settlement.model.enums.EventMarketStatus;

/** Identifies the bets affected by an event outcome and settles them. */
public interface BetSettlementService {

    /**
     * Identifies all {@link BetStatus#PENDING} bets of the outcome's event market, moves them to
     * {@link BetStatus#PENDING_SETTLEMENT} and publishes a {@link BetSettlement} for each to the
     * RocketMQ settlements topic.
     *
     * <p>The intermediate status marks the bets as in-flight: they are settled by the RocketMQ
     * listener consuming the published settlements, and a repeated outcome no longer matches them,
     * so settlements are not published twice.
     *
     * <p>Once all settlements are published, the event market is marked
     * {@link EventMarketStatus#SETTLED}, closing it for further outcomes.
     *
     * @param outcome the event outcome to settle bets against
     */
    void publishBetSettlements(EventOutcomeMessage outcome);

    /**
     * Marks the bet awaiting settlement {@link BetStatus#SETTLED} and records its result, derived
     * by comparing the participant the bet was placed on with the settlement's winner.
     *
     * <p>Only bets in {@link BetStatus#PENDING_SETTLEMENT} are settled, so a settlement for an
     * unknown bet or one in any other status (e.g. on message redelivery) is ignored.
     *
     * @param betSettlement the settlement to apply
     */
    void settleBet(BetSettlement betSettlement);
}
