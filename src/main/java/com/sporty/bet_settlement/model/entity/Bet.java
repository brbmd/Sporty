package com.sporty.bet_settlement.model.entity;

import com.sporty.bet_settlement.model.enums.BetResult;
import com.sporty.bet_settlement.model.enums.BetStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A bet placed by a user on a market of an event. */
@Entity
@Table(name = "bets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_market_id", nullable = false)
    private EventMarket eventMarket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_winner_id")
    private EventParticipant eventWinner;

    @Column(name = "bet_amount", precision = 19, scale = 2)
    private BigDecimal betAmount;

    @Enumerated(EnumType.STRING)
    @Column(length = 200)
    private BetStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 200)
    private BetResult result;

    /**
     * Settles this bet against the actual winner of the event: marks it
     * {@link BetStatus#SETTLED} and records {@link BetResult#WON} if the participant the bet was
     * placed on is the winner, {@link BetResult#LOST} otherwise.
     *
     * @param actualWinnerId identifier of the winning participant of the event
     */
    public void settle(Long actualWinnerId) {
        this.status = BetStatus.SETTLED;
        this.result = eventWinner != null && eventWinner.getId().equals(actualWinnerId)
                ? BetResult.WON
                : BetResult.LOST;
    }
}
