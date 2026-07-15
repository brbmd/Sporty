# bet-settlement

A Spring Boot service that settles bets when the outcome of a sporting event is published.

## How it works

```
PATCH /v1/events/{eventId}/event-markets/{eventMarketId}/outcomes
        │  validates event & market exist and are in a status that allows outcomes
        ▼
Kafka topic `event-outcomes`
        │  listener identifies all PENDING bets of the market,
        │  moves them to PENDING_SETTLEMENT, marks the market SETTLED
        ▼
RocketMQ topic `bet-settlements`   (one message per bet)
        │  listener settles each bet: status → SETTLED,
        │  result → WON if the bet's pick matches the winner, LOST otherwise
        ▼
Database (H2, in-memory, Liquibase-managed)
```

Every message published to either broker is also captured by dedicated audit consumer
groups and stored in the
`audits` table with its topic, partition/queue and full payload.

The database is an in-memory H2 seeded by Liquibase on startup, so state resets on every
restart.

## Prerequisites

- Docker (required for both run modes and for the tests)
- Java 21 (only when running via Gradle rather than the container)

## Running

### Option 1 — you already have Kafka and RocketMQ

Point the service at your brokers and run it:

```bash
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092 \
ROCKETMQ_NAME_SERVER=localhost:9876 \
./gradlew bootRun
```

Requirements on the broker side:

- The RocketMQ topic `bet-settlements` must exist (or the broker must run with
  `autoCreateTopicEnable=true`); the service's push consumers need a route for it at startup.
- The Kafka topics (`event-outcomes`, `event-outcomes.DLT`) are created by the service itself
  at startup.

### Option 2 — you have nothing running (one command)

```bash
docker compose up --build
```

This builds the service image and starts the whole stack: a single-node Kafka (KRaft), the
RocketMQ name server and broker, a one-shot init container that pre-creates the
`bet-settlements` topic, and the service itself. Only the service port (8080) is published;
the brokers stay internal to the compose network. Stop everything with `docker compose down`.

### Dev loop (partial, no RocketMQ needed)

```bash
./gradlew bootTestRun
```

Boots the app with a Testcontainers-provided Kafka and the RocketMQ consumers disabled.
Useful for working on the REST/Kafka side; the RocketMQ publish step still needs a reachable
name server at `ROCKETMQ_NAME_SERVER` (default `localhost:9876`) to complete the flow.

## Using the API

Interactive docs: http://localhost:8080/swagger-ui.html

The single endpoint publishes the outcome of an event market:

```bash
curl -i -X PATCH http://localhost:8080/v1/events/1/event-markets/1/outcomes \
  -H "Content-Type: application/json" \
  -d '{"eventWinnerId": 1}'
```

| Status | Meaning |
|--------|---------|
| `202`  | Outcome accepted; settlement happens asynchronously |
| `400`  | Validation failed (e.g. missing `eventWinnerId`, non-numeric ids) |
| `404`  | Event or market does not exist, or the market belongs to another event |
| `409`  | Event status is not `LIVE`/`FINISHED`, or the market is already `SETTLED` |

`eventWinnerId` is the id of the winning **event participant** (see seed data below).
A market accepts exactly one outcome: publishing it marks the market `SETTLED`, so a second
call returns `409`.

### Seed data to play with

| Event | Status | Markets | Participants |
|-------|--------|---------|--------------|
| 1 — Arsenal vs Chelsea | `LIVE` | 1 `SUSPENDED`, 2 `OPEN` | 1 Arsenal, 2 Chelsea |
| 2 — Real Madrid vs Barcelona | `SCHEDULED` (rejects outcomes) | 3 `OPEN` | 3 Real Madrid, 4 Barcelona |
| 3 — Bayern Munich vs Dortmund | `FINISHED` | 4 `SETTLED` (rejects outcomes) | 5 Bayern Munich, 6 Dortmund |

Pending bets: bet 1 (user 1, market 1, picked Arsenal), bet 2 (user 2, market 2), bet 3
(user 1, market 3). The example `curl` above settles bet 1 as `WON`.

## Configuration

| Variable | Default | Purpose |
|----------|---------|---------|
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka brokers |
| `ROCKETMQ_NAME_SERVER` | `localhost:9876` | RocketMQ name server |
| `EVENT_OUTCOMES_TOPIC` | `event-outcomes` | Kafka topic for outcomes (DLT derives from it) |
| `BET_SETTLEMENTS_TOPIC` | `bet-settlements` | RocketMQ topic for settlements |
| `APP_ROCKETMQ_CONSUMER_ENABLED` | `true` | Set `false` to run without a RocketMQ broker (consumers off) |

## Testing

```bash
./gradlew test
```

Docker must be running: the integration tests boot the app against a Testcontainers Kafka.
RocketMQ is not containerized in tests — its template is mocked and the listeners are invoked
directly.
