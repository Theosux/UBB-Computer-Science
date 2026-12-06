-- cererile de prietenie, se ruleaza dupa socialnetwork.sql

-- id-ul il genereaza baza de date
-- ON DELETE CASCADE: cand se sterge un utilizator i se sterg si cererile
CREATE TABLE IF NOT EXISTS friend_requests (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    to_id   BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    status  VARCHAR NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    date    TIMESTAMP NOT NULL,
    CHECK (from_id <> to_id)
);
