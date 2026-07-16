package com.sporty.bet_settlement.service.impl;

import com.sporty.bet_settlement.messaging.BetSettlementProducer;
import com.sporty.bet_settlement.model.dto.BetSettlement;
import com.sporty.bet_settlement.model.dto.EventOutcomeMessage;
import com.sporty.bet_settlement.model.enums.BetStatus;
import com.sporty.bet_settlement.model.enums.EventStatus;
import com.sporty.bet_settlement.repository.BetRepository;
import com.sporty.bet_settlement.repository.EventRepository;
import com.sporty.bet_settlement.service.BetSettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Default {@link BetSettlementService} implementation. */
@Slf4j
@Service
@RequiredArgsConstructor
public class BetSettlementServiceImpl implements BetSettlementService {

    private final BetRepository betRepository;
    private final EventRepository eventRepository;
    private final BetSettlementProducer betSettlementProducer;

    @Override
    @Transactional
    public void publishBetSettlements(EventOutcomeMessage outcome) {
        betRepository
                .findAllByEventIdAndStatus(outcome.eventId(), BetStatus.PENDING)
                .forEach(bet -> {
                    bet.setStatus(BetStatus.PENDING_SETTLEMENT);
                    betRepository.save(bet);
                    betSettlementProducer.publish(new BetSettlement(bet.getId(), outcome.eventWinnerId()));
                });

        eventRepository.findById(outcome.eventId()).ifPresent(event -> {
            event.setStatus(EventStatus.SETTLED);
            eventRepository.save(event);
        });
    }

    @Override
    @Transactional
    public void settleBet(BetSettlement betSettlement) {
        betRepository.findByIdAndStatus(betSettlement.betId(), BetStatus.PENDING_SETTLEMENT)
                .ifPresentOrElse(bet -> {
                    bet.settle(betSettlement.eventWinnerId());
                    betRepository.save(bet);
                }, () -> log.info("No bet {} awaiting settlement, ignoring", betSettlement.betId()));
    }
}
