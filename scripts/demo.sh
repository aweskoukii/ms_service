#!/usr/bin/env bash
# =============================================================================
# Demonstration complete : build + demarrage + validations
# Usage : ./scripts/demo.sh
# =============================================================================
set -euo pipefail

cd "$(dirname "$0")/.."

echo "==> Construction et demarrage des conteneurs"
docker compose up --build -d

echo "==> Attente d'Eureka (http://localhost:8761)"
for i in $(seq 1 60); do
  if curl -fsS http://localhost:8761/ >/dev/null 2>&1; then
    echo "    Eureka est disponible."
    break
  fi
  sleep 2
  if [ "$i" -eq 60 ]; then
    echo "ERREUR : Eureka ne repond pas. Voir 'docker compose logs eureka-server'." >&2
    exit 1
  fi
done

echo "==> Attente de l'enregistrement des services (gateway)"
for i in $(seq 1 60); do
  if curl -fsS http://localhost:9000/api/candidats/info >/dev/null 2>&1; then
    echo "    La gateway repond."
    break
  fi
  sleep 2
  if [ "$i" -eq 60 ]; then
    echo "ERREUR : la gateway ne joint pas ms-candidats. Voir les logs." >&2
    exit 1
  fi
done

echo
echo "==> 1) Services enregistres dans Eureka"
curl -s http://localhost:8761/eureka/apps \
  | grep -E "<app>|<instanceId>|<port>" || true

echo
echo "==> 2) Repartition de charge (6 appels via la gateway)"
for _ in $(seq 1 6); do
  curl -s http://localhost:9000/api/candidats/info
  echo
done

echo
echo "==> 3) Appel OpenFeign ms-reservation -> ms-candidats"
curl -s -i -X POST http://localhost:9000/api/reservations \
  -H "Content-Type: application/json" \
  -d '{"candidatId":1,"dateReservation":"2026-12-01T10:00:00"}'
echo

echo
echo "==> Termine. Dashboard : http://localhost:8761"
echo "    Logs        : docker compose logs -f"
echo "    Arret       : docker compose down"
