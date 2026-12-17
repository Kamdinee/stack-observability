# stack-observability

Projet tutoré 2026-2027 : stack d'observabilité pour une architecture microservices Java.

## Lancer la stack

```bash
docker compose up -d
```

Grafana : http://localhost:3000

## Test simple : service A et service B

Avant de coder la librairie, on vérifie la stack avec deux petits services : A appelle B.

```bash
docker compose up -d --build
```

1. Appel normal : `curl http://localhost:8091/api/a/appel`
   Dans Grafana, Explore > Tempo : une trace qui passe par service-a puis service-b.
2. Lenteur : `curl "http://localhost:8091/api/a/appel?lenteur=3000"`
   B met 3 s, A abandonne au bout de 2 s : la trace montre où le temps est passé.
3. Panne : `curl -X POST "http://localhost:8092/api/b/panne?active=true"`, puis appeler A au moins 5 fois.
   Le circuit breaker s'ouvre : A répond tout de suite « circuit ouvert ».
   - Loki : `{service_name="service-a"}` montre le passage CLOSED_TO_OPEN.
   - Prometheus : la métrique `circuit_breaker_etat` passe à 1.
4. Retour à la normale : `curl -X POST "http://localhost:8092/api/b/panne?active=false"`.
   Après 15 s, le circuit passe en semi-ouvert, puis se referme si les appels réussissent.

On peut aussi arrêter B pour de vrai : `docker compose stop service-b`.

Les services de la librairie ne sont pas lancés pendant ce test. Pour les lancer : `docker compose --profile librairie up -d --build`.
