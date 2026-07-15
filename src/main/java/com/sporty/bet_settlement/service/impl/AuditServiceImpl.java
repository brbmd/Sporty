package com.sporty.bet_settlement.service.impl;

import com.sporty.bet_settlement.model.entity.Audit;
import com.sporty.bet_settlement.model.enums.MessageSource;
import com.sporty.bet_settlement.repository.AuditRepository;
import com.sporty.bet_settlement.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Default {@link AuditService} implementation. */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;

    @Override
    @Transactional
    public void record(MessageSource source, String topic, Integer partition, String details) {
        log.debug("Auditing {} message on {}-{}", source, topic, partition);
        auditRepository.save(Audit.builder()
                .source(source)
                .topic(topic)
                .partition(partition)
                .details(details)
                .build());
    }
}
