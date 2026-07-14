package com.sporty.bet_settlement.repository;

import com.sporty.bet_settlement.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for {@link User} entities. */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}
