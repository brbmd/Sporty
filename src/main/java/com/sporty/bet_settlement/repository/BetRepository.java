package com.sporty.bet_settlement.repository;

import com.sporty.bet_settlement.model.entity.Bet;
import com.sporty.bet_settlement.model.enums.BetStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for {@link Bet} entities. */
@Repository
public interface BetRepository extends JpaRepository<Bet, Long> {

    /**
     * Finds all bets of an event market in the given status.
     *
     * @param eventId       identifier of the event
     * @param eventMarketId identifier of the market of the event
     * @param status        status the bets must be in
     * @return the matching bets
     */
    List<Bet> findAllByEventIdAndEventMarketIdAndStatus(Long eventId, Long eventMarketId, BetStatus status);

    /**
     * Finds a bet by id if it is in the given status.
     *
     * @param id     identifier of the bet
     * @param status status the bet must be in
     * @return the bet, or empty if it does not exist or is in another status
     */
    Optional<Bet> findByIdAndStatus(Long id, BetStatus status);
}
