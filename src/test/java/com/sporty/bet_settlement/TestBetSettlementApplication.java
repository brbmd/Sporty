package com.sporty.bet_settlement;

import org.springframework.boot.SpringApplication;

public class TestBetSettlementApplication {

	public static void main(String[] args) {
		SpringApplication.from(BetSettlementApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
