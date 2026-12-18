PRAGMA foreign_keys=ON;
CREATE TABLE insured(insured_id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL);
CREATE TABLE contract(contract_id INTEGER PRIMARY KEY AUTOINCREMENT, number TEXT NOT NULL UNIQUE,
 start_date TEXT NOT NULL, end_date TEXT NOT NULL, CHECK(start_date<=end_date AND date(start_date, '+0 days') IS NOT NULL AND date(start_date, '+0 days') = start_date AND date(end_date, '+0 days') IS NOT NULL AND date(end_date, '+0 days') = end_date));
CREATE TABLE program(program_id INTEGER PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE coverage(program_id INTEGER NOT NULL REFERENCES program, event_type TEXT NOT NULL
 CHECK(event_type IN ('ВУТ','ПУТ','СМЕРТЬ')), PRIMARY KEY(program_id,event_type));
CREATE TABLE policy(policy_id INTEGER PRIMARY KEY AUTOINCREMENT, contract_id INTEGER NOT NULL REFERENCES contract,
 insured_id INTEGER NOT NULL REFERENCES insured, program_id INTEGER NOT NULL REFERENCES program,
 number TEXT NOT NULL, start_date TEXT NOT NULL, end_date TEXT NOT NULL,
 CHECK(start_date<=end_date AND date(start_date, '+0 days') IS NOT NULL AND date(start_date, '+0 days') = start_date AND date(end_date, '+0 days') IS NOT NULL AND date(end_date, '+0 days') = end_date));
CREATE TABLE claim (
    claim_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    insured_id    INTEGER NOT NULL REFERENCES insured(insured_id),
    contract_id   INTEGER NOT NULL REFERENCES contract(contract_id),
    event_type    TEXT NOT NULL CHECK (event_type IN ('ВУТ','ПУТ','СМЕРТЬ')),
    channel       TEXT NOT NULL,
    received_date TEXT NOT NULL CHECK (date(received_date, '+0 days') IS NOT NULL AND date(received_date, '+0 days') = received_date),
    status        TEXT NOT NULL
);

CREATE TABLE result (
    claim_id        INTEGER PRIMARY KEY REFERENCES claim(claim_id) ON DELETE CASCADE,
    period_from     TEXT CHECK (period_from IS NULL OR date(period_from, '+0 days') IS NOT NULL AND date(period_from, '+0 days') = period_from),
    period_to       TEXT CHECK (period_to IS NULL OR date(period_to, '+0 days') IS NOT NULL AND date(period_to, '+0 days') = period_to),
    death_date      TEXT CHECK (death_date IS NULL OR date(death_date, '+0 days') IS NOT NULL AND date(death_date, '+0 days') = death_date),
    disability_date TEXT CHECK (disability_date IS NULL OR date(disability_date, '+0 days') IS NOT NULL AND date(disability_date, '+0 days') = disability_date),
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

CREATE TABLE document(document_id INTEGER PRIMARY KEY AUTOINCREMENT, claim_id INTEGER NOT NULL REFERENCES claim ON DELETE CASCADE,
 doc_type TEXT NOT NULL,file_name TEXT NOT NULL,recognition_method TEXT);
CREATE TABLE sick_period(period_id INTEGER PRIMARY KEY AUTOINCREMENT,document_id INTEGER NOT NULL REFERENCES document ON DELETE CASCADE,
 start_date TEXT NOT NULL,end_date TEXT NOT NULL,CHECK(start_date<=end_date AND date(start_date, '+0 days') IS NOT NULL AND date(start_date, '+0 days') = start_date AND date(end_date, '+0 days') IS NOT NULL AND date(end_date, '+0 days') = end_date));
CREATE TABLE doc_request(request_id INTEGER PRIMARY KEY,claim_id INTEGER NOT NULL REFERENCES claim,
 request_date TEXT NOT NULL,items TEXT NOT NULL);
CREATE INDEX claim_date ON claim(received_date);
CREATE INDEX claim_person ON claim(insured_id);
CREATE INDEX doc_claim ON document(claim_id);
CREATE INDEX period_doc ON sick_period(document_id);
