package com.sporty.bet_settlement.exception;

import com.sporty.bet_settlement.model.enums.EventStatus;
import java.util.Arrays;

/** Thrown when an event exists but its status does not allow the requested operation. */
public class EventStatusNotAllowedException extends RuntimeException {

    public EventStatusNotAllowedException(Long eventId, EventStatus actual, EventStatus[] allowed) {
        super("Event %d has status %s but the operation requires one of %s"
                .formatted(eventId, actual, Arrays.toString(allowed)));
    }
}
