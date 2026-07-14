package com.sporty.bet_settlement.repository;

import com.sporty.bet_settlement.model.entity.EventMarket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for {@link EventMarket} entities. */
@Repository
public interface EventMarketRepository extends JpaRepository<EventMarket, Long> {
}
