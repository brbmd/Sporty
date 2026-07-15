package com.sporty.bet_settlement.model.dto;

/**
 * Message published to the {@code event-outcomes} Kafka topic when the outcome of an event is
 * received.
 *
 * @param eventId       identifier of the event the outcome belongs to
 * @param eventName     human-readable name of the event
 * @param eventWinnerId identifier of the winning participant of the event
 */
public record EventOutcomeMessage(Long eventId, String eventName, Long eventWinnerId) {
}
