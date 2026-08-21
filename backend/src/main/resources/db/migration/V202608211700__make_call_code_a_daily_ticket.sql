DROP INDEX uq_visits_call_code_per_day;

CREATE UNIQUE INDEX uq_visits_call_code_per_day
    ON visits (call_code, (date(arrived_at)));
