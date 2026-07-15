package com.sporty.bet_settlement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sporty.bet_settlement.messaging.BetSettlementListener;
import com.sporty.bet_settlement.messaging.RocketMQAuditListener;
import com.sporty.bet_settlement.model.dto.BetSettlement;
import com.sporty.bet_settlement.model.entity.Bet;
import com.sporty.bet_settlement.model.enums.BetResult;
import com.sporty.bet_settlement.model.enums.BetStatus;
import com.sporty.bet_settlement.model.enums.EventStatus;
import com.sporty.bet_settlement.model.enums.MessageSource;
import com.sporty.bet_settlement.repository.AuditRepository;
import com.sporty.bet_settlement.repository.BetRepository;
import com.sporty.bet_settlement.repository.EventRepository;
import com.sporty.bet_settlement.service.AuditService;
import com.sporty.bet_settlement.service.BetSettlementService;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * End-to-end flow: PATCH outcome -> Kafka event-outcomes topic -> listener -> identification ->
 * RocketMQ bet-settlements topic -> listener -> bets settled.
 *
 * <p>Kafka is real (Testcontainers); RocketMQ is mocked at the template level, so the settlements
 * listener is invoked directly to cover the consuming side.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class BetSettlementIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BetRepository betRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private BetSettlementService betSettlementService;

    @Autowired
    private AuditService auditService;

    @Autowired
    private AuditRepository auditRepository;

    @MockitoBean
    private RocketMQTemplate rocketMQTemplate;

    /** The listener bean is disabled in tests (no broker), so it is exercised as a plain object. */
    private BetSettlementListener betSettlementListener;

    @BeforeEach
    void createListener() {
        betSettlementListener = new BetSettlementListener(betSettlementService);
    }

    @AfterEach
    void restoreSeedData() {
        List.of(1L, 2L).forEach(betId -> {
            Bet bet = betRepository.findById(betId).orElseThrow();
            bet.setStatus(BetStatus.PENDING);
            bet.setResult(null);
            betRepository.save(bet);
        });
        eventRepository.findById(1L).ifPresent(event -> {
            event.setStatus(EventStatus.LIVE);
            eventRepository.save(event);
        });
        auditRepository.deleteAll();
    }

    @Test
    @DisplayName("should identify pending bets and publish settlements when an outcome is received")
    void should_IdentifyBetsAndPublishSettlements_When_OutcomeIsReceived() throws Exception {
        // Seeded: event 1 is LIVE with pending bets 1 (picked participant 1) and 2 (picked participant 2)
        mockMvc.perform(patch("/v1/events/1/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventWinnerId": 1
                                }
                                """))
                .andExpect(status().isAccepted());

        ArgumentCaptor<BetSettlement> captor = ArgumentCaptor.forClass(BetSettlement.class);
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                verify(rocketMQTemplate, times(2)).convertAndSend(eq("bet-settlements"), captor.capture()));

        assertThat(captor.getAllValues())
                .containsExactlyInAnyOrder(new BetSettlement(1L, 1L), new BetSettlement(2L, 1L));

        // The bets are marked in-flight; final settlement happens on the RocketMQ side
        assertThat(betRepository.findById(1L).orElseThrow().getStatus())
                .isEqualTo(BetStatus.PENDING_SETTLEMENT);
        assertThat(betRepository.findById(2L).orElseThrow().getStatus())
                .isEqualTo(BetStatus.PENDING_SETTLEMENT);

        // The event is closed for further outcomes once its settlements are published
        assertThat(eventRepository.findById(1L).orElseThrow().getStatus())
                .isEqualTo(EventStatus.SETTLED);

        // The audit consumer group receives the same Kafka message and persists it
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(auditRepository.findAll())
                        .anySatisfy(audit -> {
                            assertThat(audit.getSource()).isEqualTo(MessageSource.KAFKA);
                            assertThat(audit.getTopic()).isEqualTo("event-outcomes");
                            assertThat(audit.getPartition()).isNotNull();
                            assertThat(audit.getDetails()).contains("\"eventWinnerId\":1");
                            assertThat(audit.getDetails()).contains("Arsenal vs Chelsea");
                        }));
    }

    @Test
    @DisplayName("should audit consumed RocketMQ messages")
    void should_PersistAuditRecord_When_RocketMQMessageIsConsumed() {
        MessageExt message = new MessageExt();
        message.setTopic("bet-settlements");
        message.setQueueId(2);
        message.setBody("{\"betId\":1,\"eventWinnerId\":1}".getBytes(StandardCharsets.UTF_8));

        new RocketMQAuditListener(auditService).onMessage(message);

        assertThat(auditRepository.findAll()).anySatisfy(audit -> {
            assertThat(audit.getSource()).isEqualTo(MessageSource.ROCKETMQ);
            assertThat(audit.getTopic()).isEqualTo("bet-settlements");
            assertThat(audit.getPartition()).isEqualTo(2);
            assertThat(audit.getDetails()).isEqualTo("{\"betId\":1,\"eventWinnerId\":1}");
        });
    }

    @Test
    @DisplayName("should settle the bet as won when the winner matches the bet's pick")
    void should_SettleBetAsWon_When_SettlementIsConsumed() {
        markAwaitingSettlement(1L);

        // Bet 1 was placed on participant 1
        betSettlementListener.onMessage(new BetSettlement(1L, 1L));

        Bet bet = betRepository.findById(1L).orElseThrow();
        assertThat(bet.getStatus()).isEqualTo(BetStatus.SETTLED);
        assertThat(bet.getResult()).isEqualTo(BetResult.WON);
    }

    @Test
    @DisplayName("should settle the bet as lost when the winner differs from the bet's pick")
    void should_SettleBetAsLost_When_WinnerDiffers() {
        markAwaitingSettlement(1L);

        betSettlementListener.onMessage(new BetSettlement(1L, 2L));

        Bet bet = betRepository.findById(1L).orElseThrow();
        assertThat(bet.getStatus()).isEqualTo(BetStatus.SETTLED);
        assertThat(bet.getResult()).isEqualTo(BetResult.LOST);
    }

    @Test
    @DisplayName("should ignore a redelivered settlement for an already settled bet")
    void should_IgnoreSettlement_When_BetIsAlreadySettled() {
        markAwaitingSettlement(1L);
        betSettlementListener.onMessage(new BetSettlement(1L, 1L));

        // Redelivery with a different winner must not overwrite the first settlement
        betSettlementListener.onMessage(new BetSettlement(1L, 2L));

        Bet bet = betRepository.findById(1L).orElseThrow();
        assertThat(bet.getStatus()).isEqualTo(BetStatus.SETTLED);
        assertThat(bet.getResult()).isEqualTo(BetResult.WON);
    }

    @Test
    @DisplayName("should ignore a settlement for a bet that was never marked for settlement")
    void should_IgnoreSettlement_When_BetIsStillPending() {
        // Bet 1 is PENDING, not PENDING_SETTLEMENT
        betSettlementListener.onMessage(new BetSettlement(1L, 1L));

        Bet bet = betRepository.findById(1L).orElseThrow();
        assertThat(bet.getStatus()).isEqualTo(BetStatus.PENDING);
        assertThat(bet.getResult()).isNull();
    }

    private void markAwaitingSettlement(Long betId) {
        Bet bet = betRepository.findById(betId).orElseThrow();
        bet.setStatus(BetStatus.PENDING_SETTLEMENT);
        betRepository.save(bet);
    }
}
