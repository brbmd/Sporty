package com.sporty.bet_settlement.model.dto;

/**
 * Message published to the {@code event-outcomes} Kafka topic when the outcome of an event market
 * is received.
 *
 * @param eventId       identifier of the event the outcome belongs to
 * @param eventMarketId identifier of the market of the event the outcome belongs to
 * @param eventWinnerId identifier of the winning participant of the event
 */
public record EventOutcomeMessage(Long eventId, Long eventMarketId, Long eventWinnerId) {
}
