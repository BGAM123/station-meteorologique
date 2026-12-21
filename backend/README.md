# Backend — Java 17+

Lancement Docker depuis la racine : `docker compose up --build`. Le Compose configure PostgreSQL/PostGIS et des comptes de démonstration. Identifiants locaux : `admin/admin-dev-only`, `meteorologue/meteo-dev-only`, `etudiant/student-dev-only`. Changez ces mots de passe dans `.env` avant toute utilisation hors poste de développement. Copiez `.env.example` vers `.env` pour les modifier. Si le volume `station-data` a été initialisé avec d'autres identifiants PostgreSQL, il conserve ses anciens paramètres; il faut alors utiliser le bon `DB_PASSWORD` ou réinitialiser volontairement ce volume.

Depuis ce dossier : `mvn spring-boot:run` avec PostgreSQL/PostGIS configuré via `DB_URL`, `DB_USER`, `DB_PASSWORD`. Le défaut local vise `localhost:5432`, base `station`, rôle `station`, mot de passe `station-dev-only`. Pour créer le rôle et la base sur un PostgreSQL local, exécuter une fois `psql -U postgres -d postgres -f scripts/init-local-postgres.sql` (ou appliquer le script dans pgAdmin connecté comme administrateur). Si l'installation PostgreSQL utilise un autre mot de passe administrateur, adaptez la commande; si vous changez le mot de passe du rôle `station`, définissez aussi `DB_PASSWORD` dans l'environnement IntelliJ. Ce script ne supprime aucune donnée. Pour éviter toute configuration PostgreSQL locale, démarrer plutôt la base du projet avec `docker compose up -d db`, attendre qu'elle soit healthy, puis exécuter `mvn spring-boot:run`.

Depuis la racine du projet : `docker compose up --build -d` démarre base, API et frontend.

## API disponibles

Toutes les routes API demandent HTTP Basic. Les lectures sont accessibles aux comptes authentifiés; les écritures capteurs nécessitent ADMIN.

- `GET/POST /api/sensors`, `GET/PUT/DELETE /api/sensors/{id}`, `PATCH /api/sensors/{id}/status`, `POST /api/sensors/demo`.
- `GET /api/sensors/{id}/measurements/latest` et `GET /api/measurements` avec `sensorId`, `type`, `from`, `to`, `page`, `size` combinables.
- `GET /api/stats`, `GET /api/exports/measurements.csv`, `GET /api/exports/measurements.xlsx` (exports jusqu'à 500 lignes, mêmes filtres).
- WebSocket authentifié `ws://localhost:8080/ws/measurements?token=<base64(username:password)>`, mesures émises après validation et commit.
- SOAP 1.1 `POST /soap`, WSDL `GET /soap/station.wsdl`, opération `GetMeasurements` avec `sensorId` optionnel.

Exemple SOAP de lecture de toutes les dernières mesures:

```xml
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body><GetMeasurementsRequest xmlns="urn:edu.station:weather:v1"/></soap:Body></soap:Envelope>
```

La suppression d'un capteur supprime aussi ses mesures. Les comptes sont encore des comptes de démonstration en mémoire définis par variables d'environnement; l'administration persistée des comptes reste à développer.
