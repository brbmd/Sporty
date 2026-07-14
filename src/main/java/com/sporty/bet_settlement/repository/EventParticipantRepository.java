package com.sporty.bet_settlement.repository;

import com.sporty.bet_settlement.model.entity.EventParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for {@link EventParticipant} entities. */
@Repository
public interface EventParticipantRepository extends JpaRepository<EventParticipant, Long> {
}
