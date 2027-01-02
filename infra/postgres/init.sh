#!/bin/bash
# Runs once, when the data volume is empty.
set -euo pipefail

psql -v ON_ERROR_STOP=1 \
  -v app_password="$APP_DB_PASSWORD" \
  -v ai_password="$AI_DB_PASSWORD" \
  --username postgres --dbname tovio <<'SQL'
CREATE ROLE tovio_app LOGIN PASSWORD :'app_password';
CREATE ROLE tovio_ai LOGIN PASSWORD :'ai_password';

REVOKE ALL ON DATABASE tovio FROM PUBLIC;
GRANT CONNECT ON DATABASE tovio TO tovio_app, tovio_ai;
REVOKE ALL ON SCHEMA public FROM PUBLIC;

-- Each service owns its schema. Neither can open the other one.
CREATE SCHEMA app AUTHORIZATION tovio_app;
CREATE SCHEMA ai AUTHORIZATION tovio_ai;

ALTER ROLE tovio_app SET search_path = app;
ALTER ROLE tovio_ai SET search_path = ai;
SQL
