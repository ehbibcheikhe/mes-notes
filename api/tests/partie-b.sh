#!/usr/bin/env bash

set -u

BASE="${BASE:-http://localhost:8080}"
D="${D:-$BASE/api/decisions}"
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

check "liste" 200 "$D"
check "identifiant non numérique" 400 \
    -X PUT "$D/abc" -H 'Content-Type: application/json' \
    -d '{"statut":"acceptee","reponse":"Exercice recompté."}'
check "réclamation inconnue" 404 \
    -X PUT "$D/999999" -H 'Content-Type: application/json' \
    -d '{"statut":"acceptee","reponse":"Exercice recompté."}'
check "JSON mal formé" 400 \
    -X PUT "$D/1" -H 'Content-Type: application/json' \
    -d '{"statut":'
check "statut inconnu" 400 \
    -X PUT "$D/1" -H 'Content-Type: application/json' \
    -d '{"statut":"attente","reponse":"Exercice recompté."}'
check "réponse vide" 400 \
    -X PUT "$D/1" -H 'Content-Type: application/json' \
    -d '{"statut":"acceptee","reponse":"   "}'
check "nouvelle valeur pour un refus" 400 \
    -X PUT "$D/1" -H 'Content-Type: application/json' \
    -d '{"statut":"refusee","reponse":"Refusée.","nouvelleValeur":11}'
check "nouvelle valeur de 25" 400 \
    -X PUT "$D/1" -H 'Content-Type: application/json' \
    -d '{"statut":"acceptee","reponse":"Exercice recompté.","nouvelleValeur":25}'
check "acceptation avec nouvelle valeur" 200 \
    -X PUT "$D/1" -H 'Content-Type: application/json' \
    -d '{"statut":"acceptee","reponse":"Exercice 3 recompté.","nouvelleValeur":11}'
check "seconde décision" 409 \
    -X PUT "$D/1" -H 'Content-Type: application/json' \
    -d '{"statut":"acceptee","reponse":"Exercice 3 recompté.","nouvelleValeur":11}'
check "note après décision" 200 "$BASE/api/notes?etudiant=3"

if grep -q '"valeur":11' "$TMP"; then
    printf 'valeur de la note : attendu 11, obtenu 11\n'
else
    printf 'valeur de la note : attendu 11, obtenu différent\n'
fi
