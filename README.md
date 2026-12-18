# stack-observability

Projet tutoré 2026-2027 : stack d'observabilité pour une architecture microservices Java.

## Lancer le projet

```bash
docker compose up -d --build
```

| Service | Adresse |
| --- | --- |
| Grafana (dashboard « Santé des services ») | http://localhost:3000 |
| Service de gestion (catalogue) | http://localhost:8081/api/livres |
| Service de commande | http://localhost:8082/api/commandes |

La configuration des outils (Collector, Loki, Tempo, Prometheus, Grafana) est dans `observability/`.
