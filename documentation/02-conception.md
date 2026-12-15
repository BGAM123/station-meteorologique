# Conception et architecture

Voir [Dossier des Design Patterns](03-design-patterns.md) pour les contrats d'implémentation, exemples et diagrammes dédiés de chaque patron.

## Architecture
Monolithe modulaire Spring Boot : domaine pur, application/use cases et ports, adaptateurs (JPA/PostGIS, simulateurs, événements), interfaces REST/SOAP/WebSocket. React consomme les interfaces. PostgreSQL/PostGIS conserve les données; Flyway gère les évolutions. Événements locaux au processus; une diffusion partagée sera requise pour plusieurs instances.

## Modèle de données
User, Role, UserRole; SensorType possède MeasurementType; Sensor référence SensorType et Location; Measurement référence Sensor et MeasurementType. Terminal possède Subscription vers Sensor et Notification. Application possède ApiKey (empreinte hashée). Mesures et notifications horodatées UTC. Location en `geography(Point,4326)`, index GiST. Index mesure `(sensor_id, measured_at DESC)`. Un capteur désactivé reste référencé par ses mesures.

## Contrat API initial
REST : `POST/GET /api/sensors`, `GET/PATCH /api/sensors/{id}`, `POST /api/sensors/{id}/deactivate`, `GET /api/measurements` (sensorId, type, from, to, page, size), `GET /api/sensors/{id}/measurements`, `GET /api/stats`, `POST /api/terminals`, `PUT/DELETE /api/terminals/{id}/subscriptions/{sensorId}`, `GET /api/exports?format=csv|xlsx`. Mutations réservées à ADMIN; consultation et exports contrôlés par rôle. SOAP lecture : GetSensors, GetMeasurements, GetHistory, GetStatistics, GetSensorStatus; WSDL versionné.

WebSocket `/ws`: terminal authentifié envoie SUBSCRIBE/UNSUBSCRIBE avec sensorId; reçoit `measurement.created` et `sensor.status.changed`. Autorisation serveur selon abonnement.
