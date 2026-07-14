package com.sporty.bet_settlement.exception;

import com.sporty.bet_settlement.model.enums.EventMarketStatus;
import java.util.Arrays;

/** Thrown when an event market exists but its status does not allow the requested operation. */
public class EventMarketStatusNotAllowedException extends RuntimeException {

    public EventMarketStatusNotAllowedException(Long eventMarketId, EventMarketStatus actual,
            EventMarketStatus[] allowed) {
        super("Event market %d has status %s but the operation requires one of %s"
                .formatted(eventMarketId, actual, Arrays.toString(allowed)));
    }
}
