# stack-observability

Projet tutoré 2026-2027 : stack d'observabilité pour une architecture microservices Java.

## Lancer le projet

```bash
docker compose up -d --build
```

- Grafana : http://localhost:3000
- Service de gestion : http://localhost:8081/api/livres
- Service de réservation : http://localhost:8082/api/commandes

## Générer de l'activité

```bash
# Consulter le catalogue
curl http://localhost:8081/api/livres

# Passer une commande (la réservation appelle la gestion)
curl -X POST http://localhost:8082/api/commandes -H "Content-Type: application/json" -d '{"utilisateurId": 1, "livreId": 1}'

# Commande refusée : livre en rupture de stock (Germinal)
curl -X POST http://localhost:8082/api/commandes -H "Content-Type: application/json" -d '{"utilisateurId": 1, "livreId": 5}'
```

Puis dans Grafana, menu Explore : les traces dans Tempo, les logs dans Loki, les métriques dans Prometheus.
