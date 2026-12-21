#!/usr/bin/env bash

set -u

BASE="${BASE:-http://localhost:8080}"
R="${R:-$BASE/api/reclamations}"
TMP="$(mktemp)"
trap 'rm -f "$TMP"' EXIT

check() {
    local nom="$1"
    local attendu="$2"
    shift 2

    local obtenu
    obtenu="$(curl -sS -o "$TMP" -w '%{http_code}' "$@")"
    printf '%s : attendu %s, obtenu %s\n' "$nom" "$attendu" "$obtenu"
}

check "liste" 200 "$R?etudiant=3"
check "étudiant manquant" 400 "$R"
check "réclamation inconnue" 404 "$R/999999"
check "motif trop court" 400 \
    -X POST "$R" -H 'Content-Type: application/json' \
    -d '{"etudiantId":3,"noteId":1,"motif":"court"}'
check "etudiantId envoyé en texte" 400 \
    -X POST "$R" -H 'Content-Type: application/json' \
    -d '{"etudiantId":"3","noteId":1,"motif":"La question 2 était hors programme."}'
check "JSON mal formé" 400 \
    -X POST "$R" -H 'Content-Type: application/json' \
    -d '{"etudiantId":3'
check "note d un autre étudiant" 404 \
    -X POST "$R" -H 'Content-Type: application/json' \
    -d '{"etudiantId":3,"noteId":4,"motif":"La question 2 était hors programme."}'
check "dépôt correct" 201 \
    -X POST "$R" -H 'Content-Type: application/json' \
    -d '{"etudiantId":3,"noteId":1,"motif":"La question 2 était hors programme."}'
check "second dépôt sur la même note" 409 \
    -X POST "$R" -H 'Content-Type: application/json' \
    -d '{"etudiantId":3,"noteId":1,"motif":"Une seconde réclamation sur cette note."}'
check "page" 200 "$BASE/mes-reclamations?etudiant=3"
check "dépôt trop court par la page" 400 \
    -X POST "$BASE/mes-reclamations" \
    -d 'etudiant=3&noteId=1&motif=court'
check "accès direct à la JSP" 404 "$BASE/WEB-INF/mes-reclamations.jsp"
