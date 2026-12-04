CREATE TABLE IF NOT EXISTS fund_loads (
    customer_id VARCHAR(64) NOT NULL,
    load_id VARCHAR(64) NOT NULL,
    amount DECIMAL(19, 4) NOT NULL,
    load_time TIMESTAMP WITH TIME ZONE NOT NULL,
    load_date DATE NOT NULL,
    week_start_date DATE NOT NULL,
    accepted BOOLEAN NOT NULL,
    PRIMARY KEY (customer_id, load_id)
);

CREATE INDEX IF NOT EXISTS idx_fund_loads_customer_week
    ON fund_loads (customer_id, week_start_date, accepted);