# Analyse fonctionnelle

## Contexte et objectifs
Une institution universitaire crée une filière de météorologie sans laboratoire adéquat. L'acquisition des kits physiques est complexe. La station logicielle fournit un atelier pédagogique simulé pour acquérir, historiser, traiter et exposer température, pression et humidité.

## Périmètre
Inclus : simulation extensible, capteurs géolocalisés, acquisition et validation, historique, carte, terminaux et abonnements, notifications temps réel, API REST/SOAP, exports CSV/XLSX, administration et rôles. Les vrais équipements et prévisions météorologiques sont hors périmètre initial.

## Acteurs
- Administrateur : utilisateurs, rôles, capteurs, types, simulateurs et surveillance.
- Météorologue : observation, historique, statistiques, carte et exports.
- Étudiant : consultation pédagogique autorisée.
- Application tierce : lecture par API avec clé dédiée.
- Terminal client : enregistrement et abonnements aux événements.

## Exigences fonctionnelles
| ID | Exigence | UC |
|---|---|---|
| F01 | Créer, modifier, consulter et désactiver un capteur géolocalisé | UC01 |
| F02 | Étendre les types de capteurs et paramètres | UC01 |
| F03 | Démarrer/arrêter indépendamment une simulation configurable | UC02 |
| F04 | Valider selon le capteur et historiser les valeurs valides | UC03 |
| F05 | Consulter historique filtré avec pagination | UC04 |
| F06 | Inscrire terminaux et gérer abonnements | UC05 |
| F07 | Diffuser les nouvelles mesures après persistance | UC06 |
| F08 | Fournir REST JSON et SOAP XML/WSDL | UC07 |
| F09 | Exporter un sous-ensemble CSV ou XLSX | UC08 |
| F10 | Protéger les opérations selon les rôles côté serveur | UC09 |

## Exigences non fonctionnelles
Monolithe modulaire en couches/ports-adaptateurs; Java/Spring Boot, React, PostgreSQL/PostGIS, REST/SOAP, WebSocket et Docker. Secrets hors dépôt, mots de passe hachés, clés API stockées hachées, logs sans données sensibles. UUID et horodatages explicites. La notification ne précède jamais la validation et la persistance.

## Règles métier
1. Chaque capteur référence un type et un point géographique.
2. Le type de mesure doit être compatible avec celui du capteur.
3. Valeur finie, unité canonique et bornes configurées obligatoires.
4. Donnée invalide rejetée et motif journalisé; aucune diffusion.
5. Désactivation sans suppression de l'historique.
6. Seuls les abonnés au capteur concerné reçoivent la notification.
7. Transitions : REGISTERED→ACTIVE/INACTIVE; ACTIVE→INACTIVE/FAILED/MAINTENANCE; INACTIVE→ACTIVE/MAINTENANCE; FAILED→MAINTENANCE/INACTIVE; MAINTENANCE→ACTIVE/INACTIVE.

## Ambiguïtés cadrées
Le sujet ne définit pas les limites physiques ni la rétention. Les plages sont configurables et les données de démonstration marquées fictives; elles ne sont jamais présentées comme observations réelles. Rétention illimitée dans le prototype.
