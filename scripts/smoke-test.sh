#!/usr/bin/env bash
# End-to-end check of a running system (local docker compose or the AWS deployment).
#   BASE_URL=http://localhost:8000 ADMIN_USERNAME=admin ADMIN_PASSWORD='Admin@12345' ./scripts/smoke-test.sh
set -u
BASE_URL="${BASE_URL:-http://localhost:8000}"
ADMIN_USERNAME="${ADMIN_USERNAME:-admin}"
ADMIN_PASSWORD="${ADMIN_PASSWORD:-Admin@12345}"
STUDENT="smoke$(date +%s)"
STUDENT_PASSWORD="Student@123"
FAILED=0

pass() { echo "PASS  $1"; }
fail() { echo "FAIL  $1  (expected $2, got $3)"; FAILED=1; }

# status METHOD PATH [TOKEN] [BODY] -> prints "<http-code> <body>"
call() {
  local method="$1" path="$2" token="${3:-}" body="${4:-}"
  local args=(-s -m 20 -w '\n%{http_code}' -X "$method" "$BASE_URL$path")
  [ -n "$token" ] && args+=(-H "Authorization: Bearer $token")
  [ -n "$body" ] && args+=(-H 'Content-Type: application/json' -d "$body")
  curl "${args[@]}"
}
code_of() { echo "$1" | tail -n 1; }
body_of() { echo "$1" | sed '$d'; }
expect() { # label expected response
  local got; got="$(code_of "$3")"
  if [ "$got" = "$2" ]; then pass "$1"; else fail "$1" "$2" "$got"; fi
}
token_of() { body_of "$1" | sed -n 's/.*"token"[ ]*:[ ]*"\([^"]*\)".*/\1/p'; }

echo "Smoke test against $BASE_URL"

R="$(call GET /actuator/health)";                               expect "gateway health" 200 "$R"
R="$(call POST /api/auth/register '' "{\"username\":\"$STUDENT\",\"password\":\"$STUDENT_PASSWORD\"}")"; expect "register USER" 201 "$R"
R="$(call POST /api/auth/login '' "{\"username\":\"$STUDENT\",\"password\":\"$STUDENT_PASSWORD\"}")";    expect "login USER" 200 "$R"
USER_TOKEN="$(token_of "$R")"
R="$(call POST /api/auth/login '' "{\"username\":\"$ADMIN_USERNAME\",\"password\":\"$ADMIN_PASSWORD\"}")"; expect "login ADMIN" 200 "$R"
ADMIN_TOKEN="$(token_of "$R")"
if [ -z "$USER_TOKEN" ] || [ -z "$ADMIN_TOKEN" ]; then echo "Cannot continue without tokens"; exit 1; fi

ASSET="{\"name\":\"Smoke Asset\",\"description\":\"created by smoke test\",\"assetType\":\"DESIGN\",\"owner\":\"$STUDENT\",\"licenseType\":\"INTERNAL\",\"price\":1250.5,\"status\":\"ACTIVE\"}"
R="$(call POST /api/assets "$USER_TOKEN" "$ASSET")";            expect "USER cannot create asset" 403 "$R"
R="$(call POST /api/assets "$ADMIN_TOKEN" "$ASSET")";           expect "ADMIN creates asset" 201 "$R"
ID="$(body_of "$R" | sed -n 's/.*"id"[ ]*:[ ]*\([0-9]*\).*/\1/p')"
R="$(call GET "/api/assets/$ID" "$USER_TOKEN")";                expect "USER reads asset" 200 "$R"
R="$(call GET "/api/assets/search?keyword=smoke&minPrice=1000&sortBy=price&direction=desc" "$USER_TOKEN")"
expect "search with filters" 200 "$R"
body_of "$R" | grep -q "Smoke Asset" && pass "search returns the new asset" || fail "search returns the new asset" "Smoke Asset in body" "missing"
R="$(call GET "/api/assets/search?minPrice=500&maxPrice=10" "$USER_TOKEN")"; expect "invalid price range rejected" 400 "$R"
R="$(call GET /api/assets/stats "$USER_TOKEN")";                expect "statistics" 200 "$R"
R="$(call GET "/api/assets/owner/$STUDENT" "$USER_TOKEN")";     expect "owner check (asset -> user service)" 200 "$R"
body_of "$R" | grep -q '"ownerStatus"[ ]*:[ ]*"VERIFIED"' && pass "owner verified through Eureka" || fail "owner verified through Eureka" "VERIFIED" "other"
R="$(call GET /api/assets)";                                    expect "missing token rejected" 401 "$R"
R="$(call GET /api/assets/999999 "$USER_TOKEN")";               expect "unknown asset returns 404" 404 "$R"
R="$(call DELETE "/api/assets/$ID" "$ADMIN_TOKEN")";            expect "ADMIN deletes asset" 204 "$R"

if [ "$FAILED" -eq 0 ]; then echo "ALL CHECKS PASSED"; else echo "SOME CHECKS FAILED"; exit 1; fi
