package com.sporty.bet_settlement.exception;

/** Thrown when a request references an event market that does not exist for the given event. */
public class EventMarketNotFoundException extends RuntimeException {

    public EventMarketNotFoundException(Long eventMarketId) {
        super("Event market %d does not exist".formatted(eventMarketId));
    }

    public EventMarketNotFoundException(Long eventMarketId, Long eventId) {
        super("Event market %d does not belong to event %d".formatted(eventMarketId, eventId));
    }
}
