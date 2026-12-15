# État des Design Patterns

État au 15 décembre 2026, selon le code présent dans ce dépôt.

| Pattern | État | Preuve / écart |
|---|---|---|
| Factory Method | Initial | `SensorFactory` sélectionne un `SensorCreator`; un seul créateur générique existe encore. |
| Adapter | Initial | `SimulatorPort` et `CanonicalMeasurementAdapter`; adaptateurs par source réelle à ajouter. |
| Strategy | Initial | Interface et stratégie de plage présentes; règles dédiées et plages configurables à compléter. |
| State | Initial | Transitions légales dans le domaine; historique d'état à persister. |
| Observer | Partiel | Publication après commit préparée; aucun terminal ni canal WebSocket raccordé. |
| Facade | Initial | `StationFacade` expose enregistrement, liste, historique et statistiques. |
| Repository | Initial | Ports applicatifs et adaptateurs JPA isolent Spring Data. |
| Builder | Initial | `Measurement.Builder` exige les champs structurels; règles de plage restent dans Strategy. |

Des tests de contrats couvrent des comportements représentatifs. L'exécution Maven reste à confirmer dans cet environnement.
