package com.sporty.bet_settlement.repository;

import com.sporty.bet_settlement.model.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for {@link Event} entities. */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
}
