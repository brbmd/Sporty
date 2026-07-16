package com.sporty.bet_settlement.messaging;

import static org.mockito.Mockito.verify;

import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.service.BetSettlementService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("EventOutcomeListener")
class EventOutcomeListenerTest {

    @Mock
    private BetSettlementService betSettlementService;

    @InjectMocks
    private EventOutcomeListener listener;

    @Test
    @DisplayName("should delegate the consumed outcome to the settlement service")
    void should_DelegateToService_When_OutcomeIsConsumed() {
        EventOutcomeMessage message = new EventOutcomeMessage(1L, "Arsenal vs Chelsea", 3L);

        listener.onEventOutcome(message);

        verify(betSettlementService).publishBetSettlements(message);
    }
}
