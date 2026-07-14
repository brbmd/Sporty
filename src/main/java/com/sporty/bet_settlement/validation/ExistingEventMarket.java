package com.sporty.bet_settlement.validation;

import com.sporty.bet_settlement.model.enums.EventMarketStatus;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks an {@link com.sporty.bet_settlement.model.entity.EventMarket} controller parameter to be
 * resolved from a path variable holding the event market id.
 *
 * <p>The market is loaded from the database before the handler method is invoked: if no market
 * exists for the id, or it does not belong to the event identified by {@link #eventPathVariable()},
 * the request fails with {@code 404 Not Found}; if the market's status is not one of
 * {@link #allowedStatuses()} it fails with {@code 409 Conflict}. Otherwise the loaded entity is
 * passed to the handler method.
 */
@Documented
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistingEventMarket {

    /** Name of the path variable holding the event market id. */
    String pathVariable() default "eventMarketId";

    /** Name of the path variable holding the id of the event the market must belong to. */
    String eventPathVariable() default "eventId";

    /** Statuses the market must be in for the operation to be allowed; empty allows any status. */
    EventMarketStatus[] allowedStatuses() default {};
}
