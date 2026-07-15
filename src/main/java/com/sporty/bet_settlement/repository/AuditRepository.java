package com.sporty.bet_settlement.repository;

import com.sporty.bet_settlement.model.entity.Audit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for {@link Audit} entities. */
@Repository
public interface AuditRepository extends JpaRepository<Audit, Long> {
}
