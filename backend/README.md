# Backend prototype — Java 17 requis

Depuis ce dossier : `mvn spring-boot:run` avec PostgreSQL/PostGIS configuré via `DB_URL`, `DB_USER`, `DB_PASSWORD`. Ou depuis le dossier station : `docker compose --env-file .env up --build -d`.

Endpoints initiaux : `GET /api/sensors`, `POST /api/sensors`, `POST /api/sensors/demo`, `GET /api/measurements? sensorId=<uuid>`. Les capteurs de démonstration et mesures générées sont fictifs. Le scheduler échantillonne chaque capteur actif suivant son intervalle, avec sinusoïde et bruit borné.

Ce premier incrément n'inclut pas encore l'authentification, SOAP, WebSocket, export, frontend ni les opérations de mise à jour/arrêt du simulateur. Ne l'exposez pas sur un réseau public avant ajout de sécurité.
# Incrément application

Le backend utilise maintenant une façade, des ports repository, une usine de création, un port de simulation avec adaptateur canonique, une stratégie de validation et une machine à transitions du capteur. L'historique REST accepte sensorId, type, from, to, page et size; `/api/stats` retourne les totaux.

Les modules SOAP, sécurité, WebSocket, export et interface React ne sont pas encore inclus. Consulter `../documentation/04-etat-implementation.md` pour l'état détaillé des patterns.
