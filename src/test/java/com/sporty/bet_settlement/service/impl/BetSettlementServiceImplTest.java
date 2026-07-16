package com.sporty.bet_settlement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.sporty.bet_settlement.messaging.BetSettlementProducer;
import com.sporty.bet_settlement.model.dto.BetSettlement;
import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.model.entity.Bet;
import com.sporty.bet_settlement.model.entity.Event;
import com.sporty.bet_settlement.model.entity.EventParticipant;
import com.sporty.bet_settlement.model.enums.BetResult;
import com.sporty.bet_settlement.model.enums.BetStatus;
import com.sporty.bet_settlement.model.enums.EventStatus;
import com.sporty.bet_settlement.repository.BetRepository;
import com.sporty.bet_settlement.repository.EventRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("BetSettlementServiceImpl")
class BetSettlementServiceImplTest {

    @Mock
    private BetRepository betRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private BetSettlementProducer betSettlementProducer;

    @InjectMocks
    private BetSettlementServiceImpl betSettlementService;

    @Test
    @DisplayName("should mark pending bets in-flight and publish a settlement for each")
    void should_MarkBetsAndPublish_When_PendingBetsExist() {
        Bet bet = bet(1L, BetStatus.PENDING, 3L);
        given(betRepository.findAllByEventIdAndStatus(1L, BetStatus.PENDING))
                .willReturn(List.of(bet));
        given(eventRepository.findById(1L)).willReturn(Optional.empty());

        betSettlementService.publishBetSettlements(
                new EventOutcomeMessage(1L, "Arsenal vs Chelsea", 3L));

        assertThat(bet.getStatus()).isEqualTo(BetStatus.PENDING_SETTLEMENT);
        verify(betRepository).save(bet);
        verify(betSettlementProducer).publish(new BetSettlement(1L, 3L));
    }

    @Test
    @DisplayName("should settle the event once settlements are published")
    void should_SettleEvent_When_OutcomeIsProcessed() {
        Event event = Event.builder().id(1L).status(EventStatus.LIVE).build();
        given(betRepository.findAllByEventIdAndStatus(1L, BetStatus.PENDING))
                .willReturn(List.of());
        given(eventRepository.findById(1L)).willReturn(Optional.of(event));

        betSettlementService.publishBetSettlements(
                new EventOutcomeMessage(1L, "Arsenal vs Chelsea", 3L));

        assertThat(event.getStatus()).isEqualTo(EventStatus.SETTLED);
        verify(eventRepository).save(event);
        verifyNoInteractions(betSettlementProducer);
    }

    @Test
    @DisplayName("should settle the bet as won when the winner matches the bet's pick")
    void should_SettleAsWon_When_WinnerMatchesPick() {
        Bet bet = bet(1L, BetStatus.PENDING_SETTLEMENT, 3L);
        given(betRepository.findByIdAndStatus(1L, BetStatus.PENDING_SETTLEMENT))
                .willReturn(Optional.of(bet));

        betSettlementService.settleBet(new BetSettlement(1L, 3L));

        assertThat(bet.getStatus()).isEqualTo(BetStatus.SETTLED);
        assertThat(bet.getResult()).isEqualTo(BetResult.WON);
        verify(betRepository).save(bet);
    }

    @Test
    @DisplayName("should settle the bet as lost when the winner differs from the bet's pick")
    void should_SettleAsLost_When_WinnerDiffers() {
        Bet bet = bet(1L, BetStatus.PENDING_SETTLEMENT, 3L);
        given(betRepository.findByIdAndStatus(1L, BetStatus.PENDING_SETTLEMENT))
                .willReturn(Optional.of(bet));

        betSettlementService.settleBet(new BetSettlement(1L, 99L));

        assertThat(bet.getStatus()).isEqualTo(BetStatus.SETTLED);
        assertThat(bet.getResult()).isEqualTo(BetResult.LOST);
    }

    @Test
    @DisplayName("should ignore a settlement when no bet is awaiting settlement")
    void should_IgnoreSettlement_When_BetIsNotAwaitingSettlement() {
        given(betRepository.findByIdAndStatus(1L, BetStatus.PENDING_SETTLEMENT))
                .willReturn(Optional.empty());

        betSettlementService.settleBet(new BetSettlement(1L, 3L));

        verify(betRepository, never()).save(any());
    }

    private Bet bet(Long id, BetStatus status, Long pickedParticipantId) {
        return Bet.builder()
                .id(id)
                .status(status)
                .eventWinner(EventParticipant.builder().id(pickedParticipantId).build())
                .build();
    }
}
