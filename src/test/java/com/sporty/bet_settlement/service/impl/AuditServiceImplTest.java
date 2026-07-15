package com.sporty.bet_settlement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import com.sporty.bet_settlement.model.entity.Audit;
import com.sporty.bet_settlement.model.enums.MessageSource;
import com.sporty.bet_settlement.repository.AuditRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuditServiceImpl")
class AuditServiceImplTest {

    @Mock
    private AuditRepository auditRepository;

    @InjectMocks
    private AuditServiceImpl auditService;

    @Test
    @DisplayName("should persist an audit record with all captured fields")
    void should_PersistAuditRecord_When_MessageIsRecorded() {
        auditService.record(MessageSource.KAFKA, "event-outcomes", 4, "{\"eventId\":1}");

        ArgumentCaptor<Audit> captor = ArgumentCaptor.forClass(Audit.class);
        verify(auditRepository).save(captor.capture());
        Audit audit = captor.getValue();
        assertThat(audit.getSource()).isEqualTo(MessageSource.KAFKA);
        assertThat(audit.getTopic()).isEqualTo("event-outcomes");
        assertThat(audit.getPartition()).isEqualTo(4);
        assertThat(audit.getDetails()).isEqualTo("{\"eventId\":1}");
    }
}
