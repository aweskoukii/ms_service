# projet-ms — microservices Spring Boot, conteneurisés avec Docker

Java 17 / Spring Boot 3.3.5 / Spring Cloud 2023.0.3. Bases H2 en mémoire : aucune
installation de base de données n'est nécessaire.

Ce dépôt contient l'architecture demandée pour le test du **30/11** :

| Composant | Rôle | Port(s) hôte | Nom de conteneur |
|---|---|---:|---|
| `eureka-server` | annuaire de services | 8761 | `eureka-server` |
| `ms-candidats` (≈ `ms-student-service`) | service métier | **8081** et **8082** | `ms-candidats-1`, `ms-candidats-2` |
| `ms-reservation` | réservations + appel OpenFeign | **8083** | `ms-reservation` |
| `api-gateway` | passerelle + routage dynamique | **9000** | `api-gateway` |

> Le projet existant nomme le service étudiant `ms-candidats`. Il joue exactement
> le rôle de `ms-student-service` décrit dans l'énoncé. Le port de
> `ms-reservation` passe de 8082 à **8083** afin de libérer 8082 pour la
> deuxième instance de `ms-candidats`, comme demandé (8081 / 8082).

## Architecture

```
                         ┌──────────────────────┐
     navigateur / curl   │   api-gateway :9000  │
     ───────────────────▶│  lb://ms-candidats   │
                         │  lb://ms-reservation │
                         └──────────┬───────────┘
                                    │ Eureka (service discovery)
                         ┌──────────▼───────────┐
                         │  eureka-server :8761 │
                         └──────────┬───────────┘
              ┌─────────────────────┼──────────────────────┐
              │                     │                      │
    ┌─────────▼─────────┐ ┌─────────▼─────────┐  ┌─────────▼──────────┐
    │ ms-candidats-1    │ │ ms-candidats-2    │  │ ms-reservation     │
    │ :8081             │ │ :8082             │  │ :8083              │
    └───────────────────┘ └───────────────────┘  └─────────┬──────────┘
              ▲                     ▲                      │
              └─────────────────────┴──────────────────────┘
                       OpenFeign / LoadBalancer
```

Tous les conteneurs sont sur le réseau Docker `ms-net`. Les applications ne se
joignent plus par `localhost` mais par **nom de conteneur** :
`http://eureka-server:8761/eureka/`.

## Démarrage en une commande (Docker)

Prérequis : Docker Engine + Docker Compose v2.

```bash
docker compose up --build -d
docker compose ps
```

Le `docker-compose.yml` :

- construit les 4 images (`eureka-server`, `ms-candidats`, `ms-reservation`, `api-gateway`) ;
- démarre Eureka en premier et attend son **healthcheck** (`depends_on:
  condition: service_healthy`) avant de lancer les autres services ;
- attend que les deux instances de `ms-candidats` et `ms-reservation` soient
  **healthy** avant de démarrer la gateway (évite la fenêtre de 503 due au cache
  Eureka) ;
- lance **deux instances** de `ms-candidats` avec la même image, via
  `SERVER_PORT=8081` / `SERVER_PORT=8082` ;
- injecte `EUREKA_URL=http://eureka-server:8761/eureka/` dans chaque service ;
- publie les ports 8761, 8081, 8082, 8083 et 9000.

Attendre ~1 min que les services s'enregistrent, puis ouvrir :

- Eureka : <http://localhost:8761>
- Gateway : <http://localhost:9000/api/candidats>

Arrêt :

```bash
docker compose down
```

### Construire les images séparément (optionnel)

```bash
docker build -f eureka-server/Dockerfile -t projet-ms/eureka-server:1.0.0 .
docker build -f ms-candidats/Dockerfile   -t projet-ms/ms-candidats:1.0.0 .
docker build -f ms-reservation/Dockerfile -t projet-ms/ms-reservation:1.0.0 .
docker build -f api-gateway/Dockerfile    -t projet-ms/api-gateway:1.0.0 .
```

Le contexte de build est toujours la racine du projet (le parent POM est
nécessaire à la construction des modules). Les Dockerfiles utilisent un cache
BuildKit (`--mount=type=cache`) pour partager le dépôt Maven `~/.m2` entre les
quatre images et accélérer les builds suivants.

## Vérifications rapides

```bash
# 1) Enregistrement dans Eureka (2 instances de MS-CANDIDATS attendues)
curl -s http://localhost:8761/eureka/apps | grep -E "APP|instanceId"

# 2) Passerelle -> ms-candidats (repartition entre les 2 instances)
curl -i http://localhost:9000/api/candidats
curl -i http://localhost:9000/api/candidats/info

# 3) Passerelle -> ms-candidats -> OpenFeign depuis ms-reservation
curl -i -X POST http://localhost:9000/api/reservations \
  -H "Content-Type: application/json" \
  -d '{"candidatId":1,"dateReservation":"2026-12-01T10:00:00"}'

# 4) Quel conteneur a traite la requete ?
docker compose logs ms-candidats-1 ms-candidats-2 | grep "GET /api/candidats"
```

L'en-tête `X-Instance-Id` et l'endpoint `/api/candidats/info` permettent de
visualiser la répartition de charge (voir `docs/VALIDATION.md`).

## Lancement local (sans Docker), pour rappel

Ordre : `eureka-server` → `ms-candidats` (deux fois) → `ms-reservation` → `api-gateway`.

```bash
mvn -pl eureka-server spring-boot:run
mvn -pl ms-candidats spring-boot:run
mvn -pl ms-candidats spring-boot:run -Dspring-boot.run.arguments=--server.port=8082
mvn -pl ms-reservation spring-boot:run
mvn -pl api-gateway spring-boot:run
```

En local, `EUREKA_URL` n'est pas défini : la valeur par défaut
`http://localhost:8761/eureka/` s'applique.

## URLs utiles

| Accès | URL |
|---|---|
| Eureka | <http://localhost:8761> |
| Gateway — candidats | <http://localhost:9000/api/candidats> |
| Gateway — réservations | <http://localhost:9000/api/reservations> |
| Routage dynamique par serviceId | <http://localhost:9000/ms-candidats/api/candidats> |
| Console H2 candidats | <http://localhost:8081/h2-console> (JDBC `jdbc:h2:mem:candidats_db`) |
| Console H2 réservation | <http://localhost:8083/h2-console> (JDBC `jdbc:h2:mem:reservation_db`) |

## Livrables

- code source + `docker-compose.yml` + un `Dockerfile` par composant ;
- présentation : `docs/Presentation_Test_30-11.pptx` ;
- guide de validation et checklist des captures : `docs/VALIDATION.md`.
