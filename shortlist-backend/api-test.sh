#!/usr/bin/env bash
# End-to-end check of the business rules. Start the app first, then:
#   HR_EMAIL=... HR_PASSWORD=... ./api-test.sh
# Needs curl. Use passwords without quotes or backslashes.
BASE=${BASE:-http://localhost:8080}
: "${HR_EMAIL:?set HR_EMAIL}" "${HR_PASSWORD:?set HR_PASSWORD}"
STAMP=$(date +%s)
FAIL=0
OUT=$(mktemp)

call() { # expected-status label method path [token] [body]
  local args=(-s -o "$OUT" -w '%{http_code}' -X "$3" "$BASE$4" -H 'Content-Type: application/json')
  [ -n "$5" ] && args+=(-H "Authorization: Bearer $5")
  [ -n "$6" ] && args+=(-d "$6")
  local code; code=$(curl "${args[@]}")
  if [ "$code" = "$1" ]; then echo "PASS $2"; else echo "FAIL $2 (expected $1, got $code) $(cat "$OUT")"; FAIL=1; fi
}
field() { sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p" "$OUT" | head -1; }

call 401 "no token is rejected" GET /api/candidates
call 201 "recruiter registers" POST /api/auth/register "" "{\"name\":\"Test\",\"email\":\"r$STAMP@test.com\",\"password\":\"Passw0rd!\"}"
REC=$(field token)
call 200 "HR logs in" POST /api/auth/login "" "{\"email\":\"$HR_EMAIL\",\"password\":\"$HR_PASSWORD\"}"
HR=$(field token)

NEW="{\"name\":\"Asha\",\"email\":\"c$STAMP@test.com\",\"phone\":\"9999999999\",\"position\":\"Java Developer\",\"skills\":[\"Java\"],\"experienceYears\":1}"
call 403 "HR cannot add candidate" POST /api/candidates "$HR" "$NEW"
call 201 "recruiter adds candidate" POST /api/candidates "$REC" "$NEW"
ID=$(field id)
call 200 "HR lists candidates" GET /api/candidates "$HR"
call 200 "HR sees summary" GET /api/candidates/summary "$HR"
call 403 "recruiter cannot see summary" GET /api/candidates/summary "$REC"

S=/api/candidates/$ID/status
call 409 "cannot skip APPLIED to REJECTED" PATCH "$S" "$REC" '{"status":"REJECTED"}'
call 403 "HR cannot change status" PATCH "$S" "$HR" '{"status":"SHORTLISTED"}'
call 200 "APPLIED to SHORTLISTED" PATCH "$S" "$REC" '{"status":"SHORTLISTED"}'
call 409 "cannot go back to APPLIED" PATCH "$S" "$REC" '{"status":"APPLIED"}'
call 200 "SHORTLISTED to REJECTED" PATCH "$S" "$REC" '{"status":"REJECTED"}'
call 409 "final status cannot change" PATCH "$S" "$REC" '{"status":"SHORTLISTED"}'

rm -f "$OUT"
[ $FAIL = 0 ] && echo "All checks passed" || { echo "Some checks failed"; exit 1; }
