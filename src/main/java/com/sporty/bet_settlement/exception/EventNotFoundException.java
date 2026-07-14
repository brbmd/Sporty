package com.sporty.bet_settlement.exception;

/** Thrown when a request references an event id that does not exist. */
public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(Long eventId) {
        super("Event %d does not exist".formatted(eventId));
    }
}
