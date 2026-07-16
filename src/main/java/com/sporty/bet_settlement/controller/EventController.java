package com.sporty.bet_settlement.controller;

import com.sporty.bet_settlement.messaging.EventOutcomeProducer;
import com.sporty.bet_settlement.model.dto.EventOutcome;
import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.model.entity.Event;
import com.sporty.bet_settlement.model.enums.EventStatus;
import com.sporty.bet_settlement.validation.ExistingEvent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** REST endpoints for publishing event outcomes. */
@Slf4j
@Validated
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Tag(name = "Event Outcomes", description = "Operations for publishing the outcome of finished events")
public class EventController {

    private final EventOutcomeProducer eventOutcomeProducer;

    /**
     * Receives the final outcome of an event so its bets can be settled.
     *
     * @param event        the event the outcome belongs to, resolved from the {@code eventId} path
     *                     variable and validated to exist in an allowed status
     * @param eventOutcome the outcome of the event, including the winner
     */
    @ResponseStatus(HttpStatus.ACCEPTED)
    // TODO identify the security policy and add a @PreAuthorize("#oauth2.hasAnyPermission('event.event-market.settle'))
    @Operation(
            summary = "Publish the outcome of an event",
            description = "Accepts the final outcome of a finished event, including the winner. "
                    + "The outcome is used to settle all bets placed on the event.",
            parameters = @Parameter(name = "eventId", in = ParameterIn.PATH,
                    description = "Identifier of the event the outcome belongs to", example = "3",
                    required = true))
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Outcome accepted for settlement"),
            @ApiResponse(responseCode = "400", description = "Bad request - validation failed"),
            @ApiResponse(responseCode = "404", description = "Event does not exist"),
            @ApiResponse(responseCode = "409", description = "Event status does not allow publishing an outcome"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping("/events/{eventId}/outcomes")
    public void updateEventOutcome(
            @Parameter(hidden = true)
            @ExistingEvent(allowedStatuses = {EventStatus.LIVE, EventStatus.FINISHED}) Event event,
            @Valid @RequestBody EventOutcome eventOutcome) {
        log.info("Received outcome for event {} ({}): {}", event.getId(), event.getName(), eventOutcome);
        eventOutcomeProducer.publish(
                new EventOutcomeMessage(event.getId(), event.getName(), eventOutcome.eventWinnerId()));
    }
}
