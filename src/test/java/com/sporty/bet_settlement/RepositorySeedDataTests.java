package com.sporty.bet_settlement;

import static org.assertj.core.api.Assertions.assertThat;

import com.sporty.bet_settlement.model.entity.Bet;
import com.sporty.bet_settlement.model.enums.BetResult;
import com.sporty.bet_settlement.model.enums.BetStatus;
import com.sporty.bet_settlement.repository.BetRepository;
import com.sporty.bet_settlement.repository.EventMarketRepository;
import com.sporty.bet_settlement.repository.EventParticipantRepository;
import com.sporty.bet_settlement.repository.EventRepository;
import com.sporty.bet_settlement.repository.UserRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** Verifies that the Liquibase schema, seed data and entity mappings line up. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class RepositorySeedDataTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventMarketRepository eventMarketRepository;

    @Autowired
    private EventParticipantRepository eventParticipantRepository;

    @Autowired
    private BetRepository betRepository;

    @Test
    @DisplayName("should load seed data for all tables")
    void should_LoadSeedData_When_ContextStarts() {
        assertThat(userRepository.count()).isEqualTo(3);
        assertThat(eventRepository.count()).isEqualTo(3);
        assertThat(eventMarketRepository.count()).isEqualTo(4);
        assertThat(eventParticipantRepository.count()).isEqualTo(6);
        assertThat(betRepository.count()).isEqualTo(5);
    }

    @Test
    @DisplayName("should resolve bet relations to user, event and market")
    void should_ResolveRelations_When_BetIsLoaded() {
        Bet bet = betRepository.findById(1L).orElseThrow();

        assertThat(bet.getBetAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(bet.getStatus()).isEqualTo(BetStatus.PENDING);
        assertThat(bet.getResult()).isNull();
        assertThat(bet.getUser().getFirstName()).isEqualTo("John");
        assertThat(bet.getEvent().getName()).isEqualTo("Arsenal vs Chelsea");
        assertThat(bet.getEventMarket().getName()).isEqualTo("Match Winner");
        assertThat(bet.getEventWinner().getName()).isEqualTo("Arsenal");
    }

    @Test
    @DisplayName("should map settled bet with result enum")
    void should_MapResultEnum_When_BetIsSettled() {
        Bet bet = betRepository.findById(4L).orElseThrow();

        assertThat(bet.getStatus()).isEqualTo(BetStatus.SETTLED);
        assertThat(bet.getResult()).isEqualTo(BetResult.WON);
    }
}
