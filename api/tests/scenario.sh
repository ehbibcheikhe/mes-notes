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



# ==========================================
# Tests de l'API Java (Séance 6 - TP 6)
# ==========================================
B2="http://localhost:8080"
echo "--- Tests de l'API Java ($B2) ---"

verifier_code() {
  local description="$1"
  local attendu="$2"
  local obtenu="$3"
  if [ "$attendu" = "$obtenu" ]; then
    echo "[OK] $description (Attendu: $attendu | Obtenu: $obtenu)"
  else
    echo "[ERREUR] $description (Attendu: $attendu | Obtenu: $obtenu)"
    exit 1
  fi
}

# 1. GET /api/matieres -> 200
code=$(curl -s -o /dev/null -w "%{http_code}" "$B2/api/matieres")
verifier_code "GET /api/matieres" "200" "$code"

# 2. GET /api/notes?etudiant=3 -> 200
code=$(curl -s -o /dev/null -w "%{http_code}" "$B2/api/notes?etudiant=3")
verifier_code "GET /api/notes?etudiant=3" "200" "$code"

# 3. GET /api/notes?etudiant=abc -> 400
code=$(curl -s -o /dev/null -w "%{http_code}" "$B2/api/notes?etudiant=abc")
verifier_code "GET /api/notes?etudiant=abc" "400" "$code"

# 4. Injection SQL : 3 OR 1=1 -> 400
code=$(curl -s -o /dev/null -w "%{http_code}" -G --data-urlencode "etudiant=3 OR 1=1" "$B2/api/notes")
verifier_code "GET /api/notes (SQLi OR 1=1)" "400" "$code"

# 5. Injection SQL : UNION SELECT -> 400
code=$(curl -s -o /dev/null -w "%{http_code}" -G --data-urlencode "etudiant=0 UNION SELECT 1,2,3,4, CURRENT_USER" "$B2/api/notes")
verifier_code "GET /api/notes (SQLi UNION)" "400" "$code"

# 6. GET /releve?etudiant=3 -> 200
code=$(curl -s -o /dev/null -w "%{http_code}" "$B2/releve?etudiant=3")
verifier_code "GET /releve?etudiant=3" "200" "$code"

# 7. Accès direct à la JSP dans WEB-INF -> 404
code=$(curl -s -o /dev/null -w "%{http_code}" "$B2/WEB-INF/releve.jsp")
verifier_code "GET /WEB-INF/releve.jsp" "404" "$code"

# 8. POST /releve avec note invalide (25) -> 400
code=$(curl -s -o /dev/null -w "%{http_code}" -d "etudiant=3&matiereId=1&valeur=25&commentaire=Test" "$B2/releve")
verifier_code "POST /releve (valeur=25)" "400" "$code"

# 9. POST /releve avec note valide (16.5) -> 302
code=$(curl -s -o /dev/null -w "%{http_code}" -d "etudiant=3&matiereId=1&valeur=16.5&commentaire=Bien" "$B2/releve")
verifier_code "POST /releve (note valide)" "302" "$code"

echo "--- Tous les tests de l'API Java ont réussi ! ---"
