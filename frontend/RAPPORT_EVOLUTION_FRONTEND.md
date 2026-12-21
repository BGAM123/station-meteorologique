# Évolution du frontend

Dernière mise à jour : 16 décembre 2026

## Éléments réalisés

- Création d'une application React/Vite dans `frontend/`, avec image Docker Nginx et proxy vers le backend.
- Écran de connexion HTTP Basic, conservation de session côté navigateur et déconnexion.
- Tableau de bord responsive avec indicateurs, graphiques, répartition par type, état de connexion et actualisation périodique.
- Consultation, recherche et filtrage par type des capteurs; actions pour changer leur état.
- Formulaire de création d'un capteur raccordé à `POST /api/sensors`.
- Modification et suppression de capteurs raccordées à `PUT/DELETE /api/sensors/{id}`.
- Vue Historique dédiée avec filtres capteur/type/période et pagination REST.
- Export CSV et XLSX téléchargés avec authentification Basic et filtres de recherche.
- Action SOAP qui appelle `GetMeasurements` et télécharge la réponse XML.
- WebSocket `/ws/measurements` raccordé au listener métier après commit; reconnexion automatique et bascule de l'indicateur de connexion.

## Limites de raccordement connues

- Les exports backend sont limités aux 500 mesures les plus récentes et acceptent les filtres capteur, type et dates. Augmenter la limite ou exporter par lots si un export complet est requis.
- Le ticket d'authentification WebSocket est le Basic encodé en Base64 passé en paramètre de requête; activer TLS et éviter les journaux d'URL contenant les paramètres de la poignée de main hors développement.
- Le backend utilise des comptes en mémoire dédiés au développement; le frontend ne connaît pas encore le profil/les permissions retournés par une API d'identité. Les contrôles d'accès visibles doivent suivre les rôles effectifs.
- Les vues Historique et Capteurs partagent encore le même écran; il manque des vues dédiées avec dates, pagination, tri, détails/édition de capteur et états vides/erreurs plus précis.
- Aucun parcours de bout en bout avec PostgreSQL/Docker n'a été vérifié; le moteur Docker était inaccessible dans l'environnement lors de la dernière tentative.

## À faire ensuite

1. Améliorer le ticket WebSocket avec une émission courte dédiée plutôt que le jeton Basic réutilisable.
2. Lire le rôle courant depuis une API d'identité et afficher les actions suivant ce rôle.
3. Ajouter export en lots au-delà de 500 lignes.
4. Améliorer gestion de session, retours de validation et erreurs réseau.
5. Vérifier les vues aux formats mobile/tablette/bureau et lancer un parcours Docker complet.
