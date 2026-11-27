#!/usr/bin/env bash
set -u

B="${BASE_URL:-http://localhost:3000}"
ETUDIANT_EMAIL="etudiant1@mesnotes.test"
ETUDIANT_PASS="<mot-de-passe-etudiant>"
ENSEIGNANT_EMAIL="<email-enseignant>"
ENSEIGNANT_PASS="<mot-de-passe-enseignant>"

check_code() {
  local label="$1"
  local expected="$2"
  local actual="$3"
  printf "%-48s | attendu: %-4s | obtenu: %-4s\n" "$label" "$expected" "$actual"
}

# 1. تسجيل دخول الطالب
E=$(curl -s -X POST "$B/api/auth/connexion" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ETUDIANT_EMAIL\",\"motDePasse\":\"$ETUDIANT_PASS\"}" \
  | node -e "const d = JSON.parse(require('fs').readFileSync(0,'utf8')); console.log(d.jeton ?? d.token ?? '');")

# 2. تسجيل دخول المدرّس
T=$(curl -s -X POST "$B/api/auth/connexion" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"$ENSEIGNANT_EMAIL\",\"motDePasse\":\"$ENSEIGNANT_PASS\"}" \
  | node -e "const d = JSON.parse(require('fs').readFileSync(0,'utf8')); console.log(d.jeton ?? d.token ?? '');")

# 3. اختبارات قراءة للطالب
code=$(curl -s -o /dev/null -w "%{http_code}" "$B/api/moi" -H "Authorization: Bearer $E")
check_code "GET /api/moi (etudiant)" "200" "$code"

code=$(curl -s -o /dev/null -w "%{http_code}" "$B/api/notes" -H "Authorization: Bearer $E")
check_code "GET /api/notes (etudiant)" "200" "$code"

# 4. محاولات تحايل للطالب (أمثلة من الخطوة 3)
code=$(curl -s -o /dev/null -w "%{http_code}" "$B/api/notes?etudiant=4" -H "Authorization: Bearer $E")
check_code "GET /api/notes?etudiant=4 (etudiant)" "403" "$code"

code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$B/api/notes" \
  -H "Authorization: Bearer $E" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":1,"matiereId":1,"valeur":20}')
check_code "POST /api/notes interdit (etudiant)" "403" "$code"

code=$(curl -s -o /dev/null -w "%{http_code}" "$B/api/notes")
check_code "GET /api/notes sans jeton" "401" "$code"

# 5. عمليات كتابة وتحقق للمدرّس (أمثلة من الخطوة 4)
code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$B/api/notes" \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":1,"matiereId":1,"valeur":25}')
check_code "POST /api/notes valeur=25 (invalide)" "400" "$code"

code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$B/api/notes" \
  -H "Authorization: Bearer $T" \
  -H "Content-Type: application/json" \
  -d '{"etudiantId":1,"matiereId":1,"valeur":15}')
check_code "POST /api/notes JSON mal forme" "400" "$code"
