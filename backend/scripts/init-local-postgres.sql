-- À exécuter une seule fois avec un compte PostgreSQL administrateur (ex. postgres).
-- Compatible avec une base locale existante : ne supprime aucune donnée.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'station') THEN
        CREATE ROLE station LOGIN PASSWORD 'station-dev-only';
    END IF;
END
$$;

SELECT 'CREATE DATABASE station OWNER station'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'station')\gexec

ALTER DATABASE station OWNER TO station;
GRANT ALL PRIVILEGES ON DATABASE station TO station;
