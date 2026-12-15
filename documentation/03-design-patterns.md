# Dossier des Design Patterns — contrats de réalisation

**Statut : spécification cible.** Les contrats et diagrammes ci-dessous indiquent ce que les futurs incréments doivent implémenter. Ils ne décrivent pas tous le code actuellement présent dans `backend/`. Les noms de packages sont indicatifs mais leur séparation est obligatoire : `domain`, `application.port`, `application.usecase`, `infrastructure`, `api`.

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
