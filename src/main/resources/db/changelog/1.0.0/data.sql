--liquibase formatted sql

--changeset bet-settlement:1.0.0-seed-users
INSERT INTO users (id, first_name, last_name, status, created_at, updated_at)
VALUES (1, 'John', 'Doe', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       (2, 'Jane', 'Smith', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       (3, 'Mike', 'Johnson', 'DISABLED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
ALTER TABLE users ALTER COLUMN id RESTART WITH 100;

--changeset bet-settlement:1.0.0-seed-events
INSERT INTO events (id, name, status)
VALUES (1, 'Arsenal vs Chelsea', 'LIVE'),
       (2, 'Real Madrid vs Barcelona', 'SCHEDULED'),
       (3, 'Bayern Munich vs Dortmund', 'FINISHED');
ALTER TABLE events ALTER COLUMN id RESTART WITH 100;

--changeset bet-settlement:1.0.0-seed-event-markets
INSERT INTO event_markets (id, event_id, name, status)
VALUES (1, 1, 'Match Winner', 'SUSPENDED'),
       (2, 1, 'Total Goals Over 2.5', 'OPEN'),
       (3, 2, 'Match Winner', 'OPEN'),
       (4, 3, 'Match Winner', 'SETTLED');
ALTER TABLE event_markets ALTER COLUMN id RESTART WITH 100;

--changeset bet-settlement:1.0.0-seed-event-participants
INSERT INTO event_participants (id, name, event_id)
VALUES (1, 'Arsenal', 1),
       (2, 'Chelsea', 1),
       (3, 'Real Madrid', 2),
       (4, 'Barcelona', 2),
       (5, 'Bayern Munich', 3),
       (6, 'Dortmund', 3);
ALTER TABLE event_participants ALTER COLUMN id RESTART WITH 100;

--changeset bet-settlement:1.0.0-seed-bets
INSERT INTO bets (id, user_id, event_id, event_market_id, event_winner_id, bet_amount, status, result)
VALUES (1, 1, 1, 1, 1, 50.00, 'PENDING', NULL),
       (2, 2, 1, 2, 2, 25.50, 'PENDING', NULL),
       (3, 1, 2, 3, 3, 100.00, 'PENDING', NULL),
       (4, 3, 3, 4, 5, 10.00, 'SETTLED', 'WON'),
       (5, 2, 3, 4, 6, 75.25, 'SETTLED', 'LOST');
ALTER TABLE bets ALTER COLUMN id RESTART WITH 100;
