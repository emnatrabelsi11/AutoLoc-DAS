# Atelier 3 — Couche Repository

## Choix des interfaces

| Interface | Étend | Justification |
|---|---|---|
| IAgenceRepository | `JpaRepository<Agence, Long>` | CRUD complet, `findAll` renvoie une `List`, tri et pagination disponibles. |
| IEmployeRepository | `JpaRepository<Employe, Long>` | CRUD complet ; `List` pratique pour afficher les employés. |
| IVehiculeRepository | `JpaRepository<Vehicule, Long>` | CRUD complet ; pagination utile pour la flotte. |
| IEquipementRepository | `JpaRepository<Equipement, Long>` | CRUD complet ; `findAllById` renvoie une `List`. |
| IClientRepository | `JpaRepository<Client, Long>` | CRUD complet ; tri et pagination utiles pour la liste des clients. |
| IReservationRepository | `JpaRepository<Reservation, Long>` | CRUD complet ; tri par date utile. |
| IContratRepository | `JpaRepository<Contrat, Long>` | CRUD complet, `findAll` renvoie une `List`, `saveAndFlush` disponible. |
| IPaiementRepository | `JpaRepository<Paiement, Long>` | Lecture des paiements ; création et suppression via le Contrat (composition). |
| IMaintenanceRepository | `JpaRepository<Maintenance, Long>` | CRUD complet ; tri par date utile. |

Remarque : éviter `deleteAllInBatch` / `deleteAllByIdInBatch` sur Contrat (cascade et orphanRemoval ignorés).

## Anomalies SonarQube for IDE

| Anomalie | Règle / explication | Correction apportée |
|---|---|---|
| Import générique `jakarta.persistence.*` dans les entités | java:S2208 — un import `*` masque les classes réellement utilisées et peut créer des conflits de noms | Remplacé par des imports explicites (`Entity`, `Id`, `Column`…) |
| `@ApiResponses({...})` dans les contrôleurs (39 occurrences) | java:S1710 — depuis Java 8, une annotation répétable n'a plus besoin de conteneur | Conteneur supprimé, `@ApiResponse` répétée directement |
| `LocalDate.now()` / `LocalDateTime.now()` sans fuseau (2 occurrences) | java:S8688 — le fuseau horaire utilisé est implicite | `now(ZoneId.systemDefault())` dans `VehiculeServiceImpl` et `GlobalExceptionHandler` |
| Méthodes privées n'utilisant pas l'instance (4 occurrences) | java:S2325 (règle hors profil par défaut) — une méthode sans accès à l'instance doit être `static` | `static` ajouté : `verifierDates` (×2), `calculerMontant`, `reponse` |

Après correction, l'analyseur sonar-java 8.46 (celui du plugin) ne signale plus d'anomalie avec les règles « Sonar way ».

## Démonstration CRUD

`demo/RepositoryDemo` s'exécute uniquement avec le profil `demo` (MySQL démarré) et supprime ses données à la fin :

```
mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

| Opération | Résultat observé |
|---|---|
| `save` (id null) | `INSERT` du contrat et de ses 2 paiements (cascade) |
| `findById` | `Optional` rempli si l'id existe, vide sinon |
| `save` (id existant) | `SELECT` puis `UPDATE` ; l'objet retourné n'est pas celui passé en paramètre |
| Retrait d'un paiement de la collection | `DELETE` du paiement (orphanRemoval) |
| `findAll(PageRequest.of(0, 2, tri))` | 2 contrats par montant décroissant, 3 éléments, 2 pages |
| `deleteAllByIdInBatch` | Refusé par la clé étrangère : `DataIntegrityViolationException` |
| `deleteById` | Contrat et paiements supprimés ; aucune exception si l'id n'existe plus |

![Logs de la démonstration](captures/atelier3/10-demo-repositories-logs.png)

## Captures Swagger

1. [Aperçu de l'API](captures/atelier3/01-swagger-apercu.png)
2. [POST contrat : save et cascade](captures/atelier3/02-post-contrat-save-cascade.png)
3. [GET contrats : findAll](captures/atelier3/03-get-contrats-findAll.png)
4. [GET contrat : findById](captures/atelier3/04-get-contrat-findById.png)
5. [GET contrat inexistant : 404](captures/atelier3/05-get-contrat-inexistant-404.png)
6. [PUT contrat : merge](captures/atelier3/06-put-contrat-merge.png)
7. [GET paiements avant suppression](captures/atelier3/07-get-paiements-avant-suppression.png)
8. [DELETE contrat : deleteById](captures/atelier3/08-delete-contrat-deleteById.png)
9. [GET paiements après suppression : liste vide](captures/atelier3/09-get-paiements-apres-cascade.png)
