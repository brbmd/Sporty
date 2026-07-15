package com.sporty.bet_settlement.messaging;

import static org.mockito.Mockito.verify;

import com.sporty.bet_settlement.model.dto.BetSettlement;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("BetSettlementProducer")
class BetSettlementProducerTest {

    private static final String TOPIC = "bet-settlements";

    @Mock
    private RocketMQTemplate rocketMQTemplate;

    private BetSettlementProducer producer;

    @BeforeEach
    void setUp() {
        producer = new BetSettlementProducer(TOPIC, rocketMQTemplate);
    }

    @Test
    @DisplayName("should send the settlement to the configured topic")
    void should_SendToConfiguredTopic_When_Published() {
        BetSettlement betSettlement = new BetSettlement(1L, 2L);

        producer.publish(betSettlement);

        verify(rocketMQTemplate).convertAndSend(TOPIC, betSettlement);
    }
}
