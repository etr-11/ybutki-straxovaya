CREATE TABLE claim (
    claim_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    insured_id    INTEGER NOT NULL REFERENCES insured(insured_id),
    contract_id   INTEGER NOT NULL REFERENCES contract(contract_id),
    event_type    TEXT NOT NULL CHECK (event_type IN ('ВУТ','ПУТ','СМЕРТЬ')),
    channel       TEXT NOT NULL,
    received_date TEXT NOT NULL CHECK (date(received_date) = received_date),
    status        TEXT NOT NULL
);

CREATE TABLE result (
    claim_id        INTEGER PRIMARY KEY REFERENCES claim(claim_id) ON DELETE CASCADE,
    period_from     TEXT CHECK (period_from IS NULL OR date(period_from) = period_from),
    period_to       TEXT CHECK (period_to IS NULL OR date(period_to) = period_to),
    death_date      TEXT CHECK (death_date IS NULL OR date(death_date) = death_date),
    disability_date TEXT CHECK (disability_date IS NULL OR date(disability_date) = disability_date),
    needs_review    INTEGER NOT NULL CHECK (needs_review IN (0,1)),
    reasons         TEXT
);

CREATE TABLE decision (
    claim_id        INTEGER PRIMARY KEY REFERENCES claim(claim_id) ON DELETE CASCADE,
    kind            TEXT NOT NULL CHECK (kind IN ('выплата','отказ')),
    amount          NUMERIC CHECK (amount IS NULL OR amount >= 0),
    refusal_reason  TEXT,
    approval_status TEXT NOT NULL,
    CHECK ((kind = 'выплата' AND refusal_reason IS NULL) OR (kind = 'отказ' AND amount IS NULL))
);
