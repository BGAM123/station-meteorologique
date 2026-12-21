**Design patterns** [Vue d’ensemble](#overview) [1. Factory Method](#factory) [2. Adapter](#adapter) [3. Strategy](#strategy) [4. State](#state) [5. Observer](#observer) [6. Facade](#facade) [7. Repository](#repository) [8. Builder](#builder) [Analyse](#analyse) [Ordre de mise en œuvre](#ordre)

# Dossier des design patterns, avec diagrammes rendus

Huit patterns pour une station de capteurs, du `SensorFactory` au `MeasurementBuilder`. Les neuf blocs PlantUML du fichier d’origine sont rendus ici en graphiques ; « Agrandir » élargit chaque diagramme.

Le dossier est une **spécification cible** : il décrit ce que les prochains incréments doivent implémenter, pas forcément le code actuel de `backend/`. Les packages imposés sont `domain`, `application.port`, `application.usecase`, `infrastructure` et `api`.

## Vue d’ensemble

Les huit patterns forment une chaîne : création du capteur, simulation, validation, persistance, notification. La façade est l’unique point d’entrée.

Diagramme PlantUML · Vue d’ensemble

## 1. Factory Method

Création extensible des capteurs

Problème

Le cas d’usage ne doit dépendre ni d’un `switch` ni des classes concrètes de capteurs.

Contrat

`SensorFactory` reçoit tous les `SensorCreator` par injection et en sélectionne exactement un. Zéro ou plusieurs correspondances donnent une erreur de configuration explicite.

Limites

Ajouter un type demande un nouveau créateur et une migration ou un seed de type, mais aucune modification du use case.

Diagramme PlantUML · Factory Method

## 2. Adapter

Uniformiser les simulateurs

Problème

Les moteurs de simulation produisent des formats, unités et horloges différents ; le domaine ne doit connaître aucun SDK.

Contrat

`SimulatorPort` démarre, arrête et lit un flux. Un adaptateur par source convertit format, unité et horodatage vers la forme canonique. Il ne persiste ni ne diffuse.

Limites

Le mapping doit documenter conversions et précision. Une source réelle demandera reconnexion et gestion d’horloge.

Diagramme PlantUML · Adapter

## 3. Strategy

Validation remplaçable par type

Problème

Plages, unités et règles dépendent du type de mesure ; un validateur monolithique devient un `switch` difficile à étendre.

Contrat

Chaque stratégie expose `supports(type)` et `validate(measurement)`. Le registre en choisit exactement une. Seules les mesures valides atteignent le repository.

Limites

Les seuils viennent d’une configuration validée et versionnée ; ce sont des bornes pédagogiques, pas des limites scientifiques.

Diagramme PlantUML · Strategy

## 4. State

Transitions légales du capteur

Problème

Affecter directement un enum autorise des transitions invalides et n’encapsule aucun comportement.

Contrat

Chaque état définit les transitions permises. Une transition interdite renvoie une erreur métier ; le changement validé est persisté et produit un événement de statut.

Limites

Pas de classe par état si l’état ne change aucune règle : une table de transitions suffit. L’historique doit être conservé.

Diagramme PlantUML · State

## 5. Observer

Événements vers terminaux abonnés

Problème

L’acquisition ne doit pas connaître les connexions WebSocket, et chaque terminal ne reçoit que les capteurs auxquels il est abonné.

Contrat

Après commit, l’application publie `MeasurementRecorded`. L’observateur WebSocket filtre par abonnement. L’échec d’une session est isolé et journalisé ; la mesure reste persistée.

Limites

Un événement Spring local suffit en instance unique. Avec plusieurs instances, il faut une outbox, un broker ou un mécanisme partagé.

Diagramme PlantUML · Observer

## 6. Facade

Porte d’entrée des opérations de station

Problème

Contrôleurs et clients ne doivent pas orchestrer plusieurs use cases ni connaître simulation, stockage et notification.

Contrat

`StationFacade` délègue aux use cases ; règles et transactions y restent. REST et SOAP appliquent transport et authentification, puis délèguent.

Limites

Ne pas en faire une classe fourre-tout : façade mince, ou une façade par sous-domaine.

Diagramme PlantUML · Facade

## 7. Repository

Ports de persistance

Problème

Les règles applicatives ne doivent dépendre ni de Spring Data/JPA ni de PostgreSQL.

Contrat

Les ports sont des interfaces métier ; les adaptateurs JPA traduisent entités et domaine. Pagination et filtres s’expriment en critères métier, sans type Spring Data.

Limites

Pas de repository générique sans besoin : les méthodes reflètent les opérations métier.

Diagramme PlantUML · Repository

## 8. Builder

Construction valide des mesures

Problème

Une mesure a plusieurs champs obligatoires ; les assembler depuis plusieurs adaptateurs mène à des constructeurs illisibles ou des états incomplets.

Contrat

`build()` refuse champs manquants, valeurs non finies et incohérences structurelles. Les règles contextuelles (type du capteur, plage) restent dans la Strategy.

Limites

Inutile pour un record immuable à peu de champs ; l’intérêt tient à la construction multi-adaptateur.

Diagramme PlantUML · Builder

## Analyse

Le dossier est cohérent et prudent sur les limites de chaque pattern. Sept points méritent d’être clarifiés avant l’implémentation.

- **Qui produit la `Measurement` ?** Le port retourne un `RawReading`, mais le texte et le diagramme disent aussi que l’adaptateur produit une `Measurement`. Il faut trancher : le port renvoie la mesure canonique, ou un mapper distinct la construit.
- **Doublon de règles entre Builder et Strategy** « Valeur finie » est vérifiée par les deux. Garder la structure dans le Builder et le contexte (plage, unité, type) dans la Strategy, sans répéter.
- **Dépendance d’ordre** L’adaptateur (étape 4) utilise le Builder, prévu à l’étape 8. Soit avancer le Builder, soit utiliser un constructeur provisoire.
- **`SubscriptionRepository` absent du diagramme Repository** Il est cité dans le contrat et utilisé par l’Observer, mais seuls `SensorRepository` et `MeasurementRepository` sont dessinés.
- **Machine d’états incomplète sur un point** `Maintenance` ne peut pas passer à `Failed` et `Registered` ne peut pas échouer. C’est peut-être voulu, mais ce n’est pas expliqué.
- **Vocabulaire** `Thermometer`, `Barometer`, `Hygrometer` côté capteurs, mais `Temperature`, `Pressure`, `Humidity` côté adaptateurs et validations. Un seul vocabulaire simplifierait la lecture.
- **Observer : diagramme et texte** Le diagramme montre un publisher qui notifie des observateurs ; le texte parle d’événements Spring publiés après commit. Préciser lequel des deux mécanismes est retenu.

## Ordre de mise en œuvre

À chaque incrément, mettre à jour les diagrammes et distinguer « spécifié », « implémenté » et « vérifié ».

1. Ports Repository et adaptateurs JPA, sans type Spring dans le domaine
2. Strategy de validation et tests des trois types
3. Factory, avec test d’ajout d’un type sans toucher au use case
4. Adapter de simulation, avec test de conversion et d’horodatage
5. State, avec tests de toutes les transitions
6. Observer après commit et abonnements
7. Facade, REST et SOAP vers le même use case
8. Builder, une fois le modèle de mesure stabilisé