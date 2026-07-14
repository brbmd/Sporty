package com.sporty.bet_settlement.repository;

import com.sporty.bet_settlement.model.entity.Bet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for {@link Bet} entities. */
@Repository
public interface BetRepository extends JpaRepository<Bet, Long> {
}
