CREATE TABLE IF NOT EXISTS districts (
    id BIGSERIAL PRIMARY KEY,
    district_name VARCHAR(100) NOT NULL UNIQUE,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vegetation_records (
    id BIGSERIAL PRIMARY KEY,
    district_id BIGINT NOT NULL,
    year INTEGER NOT NULL,
    month INTEGER NOT NULL,
    ndvi DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (district_id) REFERENCES districts(id),
    UNIQUE (district_id, year, month)
);

CREATE TABLE IF NOT EXISTS alerts (
    id BIGSERIAL PRIMARY KEY,
    district_id BIGINT NOT NULL,
    previous_ndvi DOUBLE PRECISION NOT NULL,
    current_ndvi DOUBLE PRECISION NOT NULL,
    percentage_change DOUBLE PRECISION NOT NULL,
    severity VARCHAR(20) NOT NULL,
    alert_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (district_id) REFERENCES districts(id)
);

CREATE INDEX IF NOT EXISTS idx_vegetation_district_id ON vegetation_records(district_id);
CREATE INDEX IF NOT EXISTS idx_vegetation_year_month ON vegetation_records(year, month);
CREATE INDEX IF NOT EXISTS idx_vegetation_district_year_month ON vegetation_records(district_id, year, month);
CREATE INDEX IF NOT EXISTS idx_alerts_district_id ON alerts(district_id);
CREATE INDEX IF NOT EXISTS idx_alerts_severity ON alerts(severity);
CREATE INDEX IF NOT EXISTS idx_alerts_alert_date ON alerts(alert_date);
