# Dossier des Design Patterns — contrats de réalisation

**Statut : conception et implémentation.** Chaque pattern présente le contrat visé et un extrait du code réellement présent dans `backend/`. Les extraits illustrent l'état actuel, avec ses limites précisées dans chaque section; ils ne signifient pas que tous les critères de réalisation du contrat sont déjà couverts.

## Vue d'ensemble

```plantuml
@startuml
[CreateSensorUseCase] --> [SensorFactory]
[SimulationScheduler] --> [SimulatorPort]
[SimulatorPort] --> [SimulatorAdapter]
[SimulatorAdapter] --> [MeasurementBuilder]
[AcquireMeasurementUseCase] --> [ValidationStrategyRegistry]
[AcquireMeasurementUseCase] --> [MeasurementRepository]
[AcquireMeasurementUseCase] --> [MeasurementRecorded]
[MeasurementRecorded] --> [TerminalObserver]
[StationFacade] --> [CreateSensorUseCase]
[StationFacade] --> [AcquireMeasurementUseCase]
[StationFacade] --> [MeasurementQueryUseCase]
[Sensor] --> [SensorState]
@enduml
```

## 1. Factory Method — création extensible des capteurs

**Problème.** Le cas d'usage ne doit pas dépendre de `if/switch` ni des classes concrètes de chaque capteur.

**Contrat.** `Sensor` est l'abstraction métier; `Thermometer`, `Barometer`, `Hygrometer` en sont les implémentations, ou des configurations d'un modèle générique si leurs comportements métier restent identiques. `SensorCreator` expose `supports(SensorType)` et `create(SensorConfig)`. `SensorFactory` reçoit une collection de créateurs enregistrés par injection et sélectionne exactement un créateur. Zéro ou plusieurs correspondances provoquent une erreur de configuration explicite.

**Exemple.** `CreateSensorUseCase` reçoit `SensorConfig(type=TEMPERATURE, ...)`, demande à `SensorFactory` la création, puis persiste par le port `SensorRepository`.

**À proscrire.** Switch central sur les types, appel direct à `new Thermometer()` dans un contrôleur, fabrique qui réalise la persistance.

**Limites.** Ajouter un type exige un nouveau créateur/adaptateur et une migration/seed de type, mais pas de modification du use case.

### Implémentation actuelle dans le backend

La fabrique injecte les créateurs Spring et vérifie qu'il existe exactement une correspondance. Pour le moment, `DefaultSensorCreator` est l'unique créateur générique.

```java
// backend/src/main/java/edu/station/application/factory/SensorFactory.java
public Sensor create(SensorConfig config) {
    List<SensorCreator> matches = creators.stream()
        .filter(creator -> creator.supports(config.type()))
        .toList();
    if (matches.size() != 1) {
        throw new IllegalArgumentException("Nombre de fabriques incompatible avec le type " + config.type());
    }
    return matches.get(0).create(config);
}
```

```plantuml
@startuml
interface Sensor
class Thermometer
class Barometer
class Hygrometer
Sensor <|.. Thermometer
Sensor <|.. Barometer
Sensor <|.. Hygrometer
interface SensorCreator { +supports(type): boolean; +create(config): Sensor }
class ThermometerCreator
class BarometerCreator
class HygrometerCreator
SensorCreator <|.. ThermometerCreator
SensorCreator <|.. BarometerCreator
SensorCreator <|.. HygrometerCreator
class SensorFactory { -creators: List<SensorCreator>; +create(config): Sensor }
SensorFactory o-- "1..*" SensorCreator
SensorCreator ..> Sensor
class CreateSensorUseCase
CreateSensorUseCase --> SensorFactory
@enduml
```

## 2. Adapter — uniformiser les simulateurs

**Problème.** Les moteurs de simulation peuvent produire des formats, unités et horloges différents; le domaine ne doit connaître aucun SDK de simulateur.

**Contrat.** `SimulatorPort` démarre/arrête un flux et produit une donnée brute (`RawReading`). Un adaptateur par source/type convertit format, unité et horodatage vers la représentation canonique. Il ne persiste ni ne diffuse. L'acquisition reste responsable des validations métier.

**Exemple.** Le simulateur du thermomètre rend `valueCelsius`; `ThermometerSimulatorAdapter` produit un `Measurement` en °C avec `measuredAt`; le use case d'acquisition valide puis enregistre.

**Limites.** Le mapping doit documenter conversions et précision; une source réelle nécessitera gestion de reconnexion et d'horloge.

### Implémentation actuelle dans le backend

Le port `MeasurementAdapter` convertit le format brut en mesure du domaine. L'adaptateur disponible accepte les types connus et construit une mesure canonique; le simulateur est encore déterministe et local.

```java
// backend/src/main/java/edu/station/application/simulation/CanonicalMeasurementAdapter.java
public Measurement adapt(Sensor sensor, RawReading reading) {
    return Measurement.builder()
        .sensorId(sensor.id())
        .type(sensor.type())
        .value(reading.value())
        .unit(reading.unit())
        .measuredAt(reading.measuredAt())
        .receivedAt(Instant.now())
        .build();
}
```

```plantuml
@startuml
interface SimulatorPort { +start(sensorId); +stop(sensorId); +read(sensorId): RawReading }
class TemperatureEngine
class PressureEngine
class HumidityEngine
class TemperatureAdapter
class PressureAdapter
class HumidityAdapter
SimulatorPort <|.. TemperatureAdapter
SimulatorPort <|.. PressureAdapter
SimulatorPort <|.. HumidityAdapter
TemperatureAdapter --> TemperatureEngine
PressureAdapter --> PressureEngine
HumidityAdapter --> HumidityEngine
class RawReading
class Measurement
TemperatureAdapter ..> RawReading
TemperatureAdapter ..> Measurement : maps to
@enduml
```

## 3. Strategy — validation remplaçable par type

**Problème.** Les plages, unités et règles dépendent du type; un validateur monolithique devient un switch difficile à étendre.

**Contrat.** `MeasurementValidationStrategy` expose `supports(type)` et `validate(measurement): ValidationResult`. Stratégies initiales : `TemperatureValidation`, `PressureValidation`, `HumidityValidation`. `ValidationStrategyRegistry` sélectionne exactement une stratégie; absence ou ambiguïté est une erreur. Les règles vérifient valeur finie, plage configurable, unité et compatibilité capteur/type.

**Exemple.** `AcquireMeasurementUseCase` charge le capteur, vérifie la correspondance de type, appelle la stratégie; seuls les résultats valides vont au repository.

**Limites.** Les seuils doivent provenir d'une configuration validée et versionnée; les bornes pédagogiques ne constituent pas des limites scientifiques universelles.

### Implémentation actuelle dans le backend

`StationService` vérifie la compatibilité capteur/mesure, sélectionne la stratégie prenant en charge le type, puis valide avant persistance. La stratégie actuelle applique les bornes définies dans `SensorType`.

```java
// backend/src/main/java/edu/station/application/StationService.java
MeasurementValidationStrategy validator = validators.stream()
    .filter(candidate -> candidate.supports(measurement.type()))
    .findFirst()
    .orElseThrow();
validator.validate(measurement);
measurements.save(measurement);
events.publishEvent(measurement);
```

```java
// backend/src/main/java/edu/station/application/validation/RangeValidationStrategy.java
public void validate(Measurement measurement) {
    if (measurement.value() < measurement.type().min
            || measurement.value() > measurement.type().max) {
        throw new IllegalArgumentException("Valeur hors plage pour " + measurement.type());
    }
}
```

```plantuml
@startuml
interface MeasurementValidationStrategy { +supports(type): boolean; +validate(measurement): ValidationResult }
class TemperatureValidation
class PressureValidation
class HumidityValidation
MeasurementValidationStrategy <|.. TemperatureValidation
MeasurementValidationStrategy <|.. PressureValidation
MeasurementValidationStrategy <|.. HumidityValidation
class ValidationStrategyRegistry { +forType(type): MeasurementValidationStrategy }
ValidationStrategyRegistry o-- "1..*" MeasurementValidationStrategy
class AcquireMeasurementUseCase
AcquireMeasurementUseCase --> ValidationStrategyRegistry
@enduml
```

## 4. State — transitions légales du capteur

**Problème.** Affecter directement un enum permet des transitions invalides et n'encapsule pas le comportement associé à l'état.

**Contrat.** `SensorState` expose les commandes `activate`, `deactivate`, `fail`, `beginMaintenance`, `resume` ou une transition contrôlée. Chaque état concret définit les transitions permises. Transition interdite retourne une erreur métier; le changement validé est ensuite persisté et produit un événement de statut.

**Exemple.** `ActiveState.fail(sensor)` bascule en FAILED; `RegisteredState.fail(sensor)` refuse.

**Limites.** Éviter une classe par état si l'état ne change aucune règle; dans ce cas une machine de transitions explicite est suffisante. L'historique des transitions doit être conservé.

### Implémentation actuelle dans le backend

Le domaine garde une table de transitions autorisées et `Sensor.transition` refuse toute transition non permise avant de produire un nouveau record immuable.

```java
// backend/src/main/java/edu/station/domain/Sensor.java
public Sensor transition(SensorStatus target) {
    if (!SensorStates.of(status).allows(target)) {
        throw new IllegalStateException("Transition interdite: " + status + " -> " + target);
    }
    return new Sensor(id, reference, name, type, latitude, longitude, target,
        intervalSeconds, baseline, amplitude, createdAt);
}
```

```plantuml
@startuml
[*] --> Registered
Registered --> Active : activate
Registered --> Inactive : deactivate
Active --> Inactive : deactivate
Active --> Failed : fail
Active --> Maintenance : beginMaintenance
Inactive --> Active : activate
Inactive --> Maintenance : beginMaintenance
Failed --> Maintenance : beginMaintenance
Failed --> Inactive : deactivate
Maintenance --> Active : resume
Maintenance --> Inactive : deactivate
@enduml
```

## 5. Observer — événements vers terminaux abonnés

**Problème.** Le cas d'acquisition ne doit pas connaître les connexions WebSocket et chaque terminal ne doit recevoir que les capteurs souscrits.

**Contrat.** Après commit de la mesure, l'application publie `MeasurementRecorded`. `TerminalObserver`/`WebSocketNotifier` consulte les abonnements autorisés et transmet l'événement aux seules sessions correspondantes. L'échec d'une session est isolé et journalisé; la mesure reste persistée. Les événements de statut suivent le même chemin.

**Exemple.** `AcquireMeasurementUseCase` commit, puis publie l'événement; le listener WebSocket filtre par sensorId et abonnement actif.

**Limites.** Événement Spring local suffisant en instance unique; plusieurs instances exigent outbox/broker ou mécanisme partagé pour éviter pertes et incohérences.

### Implémentation actuelle dans le backend

Le listener reçoit l'événement seulement après le commit de la transaction. Il délègue à un handler WebSocket qui sérialise et diffuse la mesure aux sessions ouvertes. Le filtrage par terminal abonné n'est pas encore modélisé.

```java
// backend/src/main/java/edu/station/infrastructure/MeasurementEventListener.java
@TransactionalEventListener
public void afterCommit(Measurement measurement) {
    webSocket.broadcast(measurement);
}
```

```plantuml
@startuml
interface Observer { +onEvent(event) }
class MeasurementEventPublisher { +publish(event) }
class WebSocketTerminalObserver
class SubscriptionRepository
class WebSocketSessionRegistry
Observer <|.. WebSocketTerminalObserver
MeasurementEventPublisher --> Observer : notifies
WebSocketTerminalObserver --> SubscriptionRepository : recipients(sensorId)
WebSocketTerminalObserver --> WebSocketSessionRegistry : send(event)
class AcquireMeasurementUseCase
AcquireMeasurementUseCase --> MeasurementEventPublisher : after commit
@enduml
```

## 6. Facade — porte d'entrée des opérations de station

**Problème.** Contrôleurs et clients ne doivent pas orchestrer plusieurs cas d'usage ni dépendre des détails de simulation, stockage et notification.

**Contrat.** `StationFacade` propose des opérations applicatives cohérentes (registerSensor, startSimulation, stopSimulation, acquire, queryHistory, export). Elle délègue aux use cases; règles et transactions restent dans ces derniers. Les contrôleurs appliquent transport/authentification puis délèguent.

**Limites.** Ne pas transformer la façade en classe fourre-tout; garder une façade applicative mince ou plusieurs façades par sous-domaine.

### Implémentation actuelle dans le backend

Les contrôleurs REST et le endpoint SOAP délèguent leurs opérations à `StationFacade`, qui orchestre le service de station et les requêtes de mesures.

```java
// backend/src/main/java/edu/station/application/StationFacade.java
public Sensor registerSensor(String reference, String name, SensorType type,
        double latitude, double longitude, int interval, double baseline, double amplitude) {
    return station.create(reference, name, type, latitude, longitude, interval, baseline, amplitude);
}

public List<Measurement> history(UUID sensorId, SensorType type,
        Instant from, Instant to, int page, int size) {
    return queries.search(new MeasurementCriteria(sensorId, type, from, to, page, size));
}
```

```plantuml
@startuml
class RestController
class SoapEndpoint
class StationFacade { +registerSensor(); +startSimulation(); +queryHistory(); +exportData() }
class SensorUseCases
class SimulationUseCases
class MeasurementUseCases
class ExportUseCases
RestController --> StationFacade
SoapEndpoint --> StationFacade
StationFacade --> SensorUseCases
StationFacade --> SimulationUseCases
StationFacade --> MeasurementUseCases
StationFacade --> ExportUseCases
@enduml
```

## 7. Repository — ports de persistance

**Problème.** Les règles applicatives ne doivent pas dépendre de Spring Data/JPA ou de PostgreSQL.

**Contrat.** Les interfaces `SensorRepository`, `MeasurementRepository`, `SubscriptionRepository` sont des ports applicatifs/domainiques. Les adaptateurs `JpaSensorRepositoryAdapter`, etc. implémentent ces ports et traduisent entités DB/domaines. Les use cases ne voient que les interfaces. Pagination et filtres sont exprimés en critères métier, sans types Spring Data dans les ports.

**Limites.** Ne pas créer des repositories génériques sans besoin; les méthodes reflètent les opérations métier requises.

### Implémentation actuelle dans le backend

Le service dépend du port applicatif `SensorRepository`; l'adaptateur JPA transforme les objets du domaine en entités et inversement.

```java
// backend/src/main/java/edu/station/application/port/SensorRepository.java
public interface SensorRepository {
    Sensor save(Sensor sensor);
    Optional<Sensor> findById(UUID id);
    Optional<Sensor> findByReference(String reference);
    List<Sensor> findAll();
    void delete(UUID id);
}
```

```java
// backend/src/main/java/edu/station/infrastructure/JpaSensorRepositoryAdapter.java
public Sensor save(Sensor sensor) {
    return jpa.save(new SensorEntity(sensor)).toDomain();
}
```

```plantuml
@startuml
interface SensorRepository { +save(sensor); +findById(id); +findAll(criteria) }
interface MeasurementRepository { +save(measurement); +search(criteria, page) }
class JpaSensorRepositoryAdapter
class JpaMeasurementRepositoryAdapter
class SpringDataSensorJpa
class SpringDataMeasurementJpa
SensorRepository <|.. JpaSensorRepositoryAdapter
MeasurementRepository <|.. JpaMeasurementRepositoryAdapter
JpaSensorRepositoryAdapter --> SpringDataSensorJpa
JpaMeasurementRepositoryAdapter --> SpringDataMeasurementJpa
class CreateSensorUseCase
class AcquireMeasurementUseCase
CreateSensorUseCase --> SensorRepository
AcquireMeasurementUseCase --> MeasurementRepository
@enduml
```

## 8. Builder — construction valide des mesures

**Problème.** Une mesure a plusieurs champs obligatoires et leur assemblage depuis les adaptateurs peut conduire à des constructeurs difficiles à lire ou des états incomplets.

**Contrat.** `Measurement.builder()` collecte sensorId, type, value, unit, measuredAt et receivedAt; `build()` refuse les champs manquants, valeurs non finies et incohérences structurelles. Les règles métier contextuelles (type du capteur, plage autorisée) demeurent dans la Strategy.

**Exemple.** L'adaptateur mappe la lecture brute avec `Measurement.builder().sensorId(...).type(...).value(...).unit(...).measuredAt(...).receivedAt(...).build()`.

**Limites.** Pour un record immuable à peu de champs, Builder peut être inutile; son intérêt est la construction multi-adaptateur et les champs obligatoires explicites.

### Implémentation actuelle dans le backend

Le Builder valide les champs obligatoires au `build()`, puis le constructeur de `Measurement` contrôle les invariants structurels, notamment la finitude de la valeur et l'unité canonique.

```java
// backend/src/main/java/edu/station/domain/Measurement.java
public Measurement build() {
    if (sensorId == null || type == null || value == null || unit == null
            || measuredAt == null || receivedAt == null) {
        throw new IllegalStateException("Champs de mesure manquants");
    }
    return new Measurement(UUID.randomUUID(), sensorId, type, value,
        unit, measuredAt, receivedAt);
}
```

```plantuml
@startuml
class Measurement {
 -UUID id
 -UUID sensorId
 -MeasurementType type
 -double value
 -String unit
 -Instant measuredAt
 -Instant receivedAt
 +builder(): MeasurementBuilder
}
class MeasurementBuilder {
 +sensorId(id)
 +type(type)
 +value(value)
 +unit(unit)
 +measuredAt(time)
 +receivedAt(time)
 +build(): Measurement
}
Measurement ..> MeasurementBuilder : creates
class SimulatorAdapter
SimulatorAdapter --> MeasurementBuilder
@enduml
```

## Ordre d'implémentation et critères d'acceptation

1. Introduire les ports Repository et adaptateurs JPA; aucun type Spring ne doit fuiter dans le domaine/application.
2. Ajouter validation Strategy et tests des trois types, bornes, unité et compatibilité.
3. Ajouter Factory et test d'ajout d'un type sans changement du use case.
4. Ajouter Adapter de simulation et test conversion/horodatage.
5. Ajouter State et tests de toutes les transitions autorisées/interdites.
6. Ajouter événement Observer après commit et abonnements; tester qu'un non-abonné ne reçoit rien.
7. Ajouter Facade et vérifier que REST/SOAP délèguent au même cas d'usage.
8. Ajouter Builder lorsque le modèle final des mesures est stabilisé.

À chaque incrément, mettre à jour les diagrammes et distinguer « spécifié », « implémenté » et « vérifié » dans la documentation.
