package com.sporty.bet_settlement.validation;

import com.sporty.bet_settlement.model.enums.EventStatus;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks an {@link com.sporty.bet_settlement.model.entity.Event} controller parameter to be
 * resolved from a path variable holding the event id.
 *
 * <p>The event is loaded from the database before the handler method is invoked: if no event
 * exists for the id the request fails with {@code 404 Not Found}, and if the event's status is not
 * one of {@link #allowedStatuses()} it fails with {@code 409 Conflict}. Otherwise the loaded
 * entity is passed to the handler method.
 */
@Documented
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExistingEvent {

    /** Name of the path variable holding the event id. */
    String pathVariable() default "eventId";

    /** Statuses the event must be in for the operation to be allowed; empty allows any status. */
    EventStatus[] allowedStatuses() default {};
}
