CREATE EXTENSION IF NOT EXISTS postgis;
CREATE TABLE sensors (
 id UUID PRIMARY KEY, reference VARCHAR(80) NOT NULL UNIQUE, name VARCHAR(160) NOT NULL,
 type VARCHAR(32) NOT NULL CHECK (type IN ('TEMPERATURE','PRESSURE','HUMIDITY')),
 latitude DOUBLE PRECISION NOT NULL CHECK(latitude BETWEEN -90 AND 90),
 longitude DOUBLE PRECISION NOT NULL CHECK(longitude BETWEEN -180 AND 180),
 location geography(Point,4326) GENERATED ALWAYS AS (ST_SetSRID(ST_MakePoint(longitude,latitude),4326)::geography) STORED,
 status VARCHAR(20) NOT NULL, interval_seconds INTEGER NOT NULL CHECK(interval_seconds > 0),
 baseline DOUBLE PRECISION NOT NULL, amplitude DOUBLE PRECISION NOT NULL CHECK(amplitude >= 0), created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX sensors_location_gix ON sensors USING GIST(location);
CREATE TABLE measurements (
 id UUID PRIMARY KEY, sensor_id UUID NOT NULL REFERENCES sensors(id),
 type VARCHAR(32) NOT NULL CHECK(type IN ('TEMPERATURE','PRESSURE','HUMIDITY')),
 value DOUBLE PRECISION NOT NULL, unit VARCHAR(12) NOT NULL,
 measured_at TIMESTAMPTZ NOT NULL, received_at TIMESTAMPTZ NOT NULL,
 CHECK ((type='TEMPERATURE' AND unit='°C' AND value BETWEEN -50 AND 60) OR (type='PRESSURE' AND unit='hPa' AND value BETWEEN 800 AND 1100) OR (type='HUMIDITY' AND unit='%' AND value BETWEEN 0 AND 100))
);
CREATE INDEX measurements_sensor_time_idx ON measurements(sensor_id, measured_at DESC);
CREATE INDEX measurements_time_idx ON measurements(measured_at DESC);
CREATE INDEX IF NOT EXISTS measurements_type_time_idx ON measurements(type, measured_at DESC);
