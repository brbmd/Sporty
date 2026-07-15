package com.sporty.bet_settlement.model.dto;

/**
 * Settlement instruction for a single bet, published to the {@code bet-settlements} RocketMQ
 * topic. The consuming listener derives the bet's result by comparing the participant the bet was
 * placed on with the winner carried here.
 *
 * @param betId         identifier of the bet to settle
 * @param eventWinnerId identifier of the winning participant of the event
 */
public record BetSettlement(Long betId, Long eventWinnerId) {
}
