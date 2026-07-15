package com.sporty.bet_settlement.messaging;

import static org.mockito.Mockito.verify;

import com.sporty.bet_settlement.model.enums.MessageSource;
import com.sporty.bet_settlement.service.AuditService;
import java.nio.charset.StandardCharsets;
import org.apache.rocketmq.common.message.MessageExt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("RocketMQAuditListener")
class RocketMQAuditListenerTest {

    @Mock
    private AuditService auditService;

    @InjectMocks
    private RocketMQAuditListener listener;

    @Test
    @DisplayName("should record the consumed message with its topic, queue and raw body")
    void should_RecordAudit_When_SettlementIsConsumed() {
        MessageExt message = new MessageExt();
        message.setTopic("bet-settlements");
        message.setQueueId(2);
        message.setBody("{\"betId\":1,\"eventWinnerId\":3}".getBytes(StandardCharsets.UTF_8));

        listener.onMessage(message);

        verify(auditService).record(MessageSource.ROCKETMQ, "bet-settlements", 2,
                "{\"betId\":1,\"eventWinnerId\":3}");
    }
}
