package com.sporty.bet_settlement.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * The final outcome of a sporting event, used to trigger settlement of its bets.
 *
 * @param eventWinnerId identifier of the winner of the event
 */
@Schema(description = "Final outcome of a sporting event, used to settle the bets placed on it")
public record EventOutcome(

        @Schema(description = "Identifier of the winner of the event", example = "1",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "eventWinnerId is required")
        Long eventWinnerId) {
}
