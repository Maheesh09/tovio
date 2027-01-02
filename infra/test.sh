#!/bin/bash
# Checks the local infrastructure in a separate Compose project, so your own data is not touched.
set -euo pipefail
cd "$(dirname "$0")/.."

export POSTGRES_PORT=15432 REDIS_PORT=16379 S3_PORT=18333
services=(postgres redis seaweedfs)
compose() { docker compose -p tovio-test --env-file .env.example "$@"; }
trap 'compose down -v >/dev/null 2>&1' EXIT

pass() { echo "ok    $1"; }
fail() { echo "FAIL  $1"; exit 1; }
expect() {
  if [[ "$2" != "$3" ]]; then fail "$1 (expected '$3', got '$2')"; fi
  pass "$1"
}

sql() {
  local user=$1 password=$2 query=$3
  compose exec -T -e PGPASSWORD="$password" postgres \
    psql -h 127.0.0.1 -U "$user" -d tovio -v ON_ERROR_STOP=1 -qtAc "$query" 2>&1
}
as_app() { sql tovio_app local-app-password "$1"; }
as_ai() { sql tovio_ai local-ai-password "$1"; }
denied() {
  local output
  if output=$("$2" "$3"); then fail "$1 (it was allowed)"; fi
  if [[ "$output" != *"permission denied"* ]]; then fail "$1 ($output)"; fi
  pass "$1"
}

s3() {
  curl -sS -o /dev/null -w '%{http_code}' --noproxy 127.0.0.1 \
    --aws-sigv4 aws:amz:us-east-1:s3 --user local-access-key:local-secret-key "$@"
}
s3_url=http://127.0.0.1:$S3_PORT/test-bucket

compose down -v >/dev/null 2>&1
compose up -d --wait --quiet-pull "${services[@]}" >/dev/null 2>&1 || { compose ps; compose logs --tail 30; fail "services start healthy"; }
pass "services start healthy"

as_app "CREATE TABLE app.probe (id int); INSERT INTO app.probe VALUES (1)" >/dev/null
as_ai "CREATE TABLE ai.probe (id int)" >/dev/null
pass "each user can write to its own schema"
denied "ai user cannot read the app schema" as_ai "SELECT * FROM app.probe"
denied "ai user cannot create tables in the app schema" as_ai "CREATE TABLE app.intruder (id int)"
denied "app user cannot read the ai schema" as_app "SELECT * FROM ai.probe"
denied "ai user cannot use the public schema" as_ai "CREATE TABLE public.intruder (id int)"

expect "redis never evicts keys" \
  "$(compose exec -T redis redis-cli config get maxmemory-policy | tail -1)" noeviction
compose exec -T redis redis-cli set probe queued >/dev/null

expect "storage rejects anonymous requests" \
  "$(curl -s -o /dev/null -w '%{http_code}' --noproxy 127.0.0.1 -X PUT "$s3_url")" 403
expect "storage creates a bucket" "$(s3 -X PUT "$s3_url")" 200
expect "storage accepts a file" "$(s3 -X PUT --data-binary hello "$s3_url/probe.txt")" 200

compose down >/dev/null 2>&1
compose up -d --wait "${services[@]}" >/dev/null 2>&1 || fail "services restart healthy"
expect "database rows survive a restart" "$(as_app 'SELECT count(*) FROM app.probe')" 1
expect "queued jobs survive a restart" "$(compose exec -T redis redis-cli get probe)" queued
expect "files survive a restart" "$(s3 "$s3_url/probe.txt")" 200
echo "All infrastructure checks passed."
