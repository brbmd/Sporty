package com.sporty.bet_settlement.messaging;

import static org.mockito.Mockito.verify;

import com.sporty.bet_settlement.model.dto.BetSettlement;
import com.sporty.bet_settlement.service.BetSettlementService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("BetSettlementListener")
class BetSettlementListenerTest {

    @Mock
    private BetSettlementService betSettlementService;

    @InjectMocks
    private BetSettlementListener listener;

    @Test
    @DisplayName("should delegate the consumed settlement to the settlement service")
    void should_DelegateToService_When_SettlementIsConsumed() {
        BetSettlement betSettlement = new BetSettlement(1L, 2L);

        listener.onMessage(betSettlement);

        verify(betSettlementService).settleBet(betSettlement);
    }
}
