# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

A bet-settlement service: Spring Boot 4.0.7 on Java 21, built with Gradle. Currently a fresh Spring Initializr skeleton — the only main class is `BetSettlementApplication`. Stack: Spring MVC (REST), Spring Data JPA (H2 at runtime), Spring for Apache Kafka, Liquibase migrations, Bean Validation, springdoc OpenAPI UI, Lombok.

The base package is `com.sporty.bet_settlement` (underscore, not dash — `bet-settlement` is not a valid package name).

## Commands

```bash
./gradlew build                 # compile + test
./gradlew test                  # run all tests
./gradlew test --tests "com.sporty.bet_settlement.BetSettlementIntegrationTests"          # single test class
./gradlew test --tests "com.sporty.bet_settlement.RepositorySeedDataTests.should_LoadSeedData_When_ContextStarts"  # single test method
./gradlew bootRun               # run the app (real Kafka must be available)
./gradlew bootTestRun           # run locally with Testcontainers-provided Kafka (preferred for dev)
```

There is no lint/format tooling configured.

## Docker

`docker compose up --build` starts the full stack: single-node Kafka (KRaft), RocketMQ name server + broker, a one-shot `rocketmq-init` container that pre-creates the `bet-settlements` topic (the app's push consumers need an existing route at startup), and the service on `localhost:8080`. Only port 8080 is published; the brokers stay internal to the compose network. The Dockerfile is a multi-stage build (`bootJar`, tests are not run in the image build).

## Testing setup

Tests and local dev use Testcontainers and therefore **require Docker running**. `TestcontainersConfiguration` (src/test) provides a Kafka container (`apache/kafka-native:latest`) wired via `@ServiceConnection`; test classes import it with `@Import(TestcontainersConfiguration.class)`. `TestBetSettlementApplication` is the dev-time entry point that boots the real app with that container (what `bootTestRun` runs). The database in tests is H2 (runtime-only dependency), not containerized.

## Database migrations

Liquibase runs on startup. Master changelog: `src/main/resources/db/changelog/changelog-master.yaml` (a non-default name — it is wired up via `spring.liquibase.change-log` in `application.yaml`). It includes, in order: `1.0.0/structure.sql` (tables), `1.0.0/data.sql` (seed data), and `1.0/changelog.xml`. The SQL files use Liquibase formatted-SQL headers (`--changeset author:id`). Table names are plural (`users`, `events`, `event_markets`, `event_participants`, `bets`); this also avoids the H2 reserved word `user`. New migrations go in a versioned subdirectory under `db/changelog/` and must be included from the master changelog (or a changelog it includes). Because Liquibase runs at startup, a broken include anywhere in the chain fails app boot and every `@SpringBootTest`.

## Configuration

`src/main/resources/application.yaml` — currently only sets the application name; Kafka/JPA/Liquibase all rely on Spring Boot auto-configuration defaults (and `@ServiceConnection` in tests).
