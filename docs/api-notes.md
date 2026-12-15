# Atelier 5 — API REST, Postman et Swagger

URL de base : `http://localhost:8081/api` (port et context-path définis dans `application.properties`).

## A. Endpoints

| Contrôleur | Verbe et route | Service appelé | Succès | Erreurs |
|---|---|---|---|---|
| ContratController | GET /api/contrats | findAll() | 200 | - |
| ContratController | GET /api/contrats/{id} | findById(id) | 200 | 404 |
| ContratController | POST /api/contrats | create(dto) | 201 | 400 |
| ContratController | PUT /api/contrats/{id} | update(id, dto) | 200 | 400, 404 |
| ContratController | DELETE /api/contrats/{id} | deleteById(id) | 204 | 404, 409 |
| AgenceController | GET /api/agences | findAll() | 200 | - |
| AgenceController | GET /api/agences/{id} | findById(id) | 200 | 404 |
| AgenceController | POST /api/agences | create(dto) | 201 | 400 |
| AgenceController | PUT /api/agences/{id} | update(id, dto) | 200 | 400, 404 |
| AgenceController | DELETE /api/agences/{id} | deleteById(id) | 204 | 404, 409 |
| EmployeController | GET /api/employes | findAll() | 200 | - |
| EmployeController | GET /api/employes/{id} | findById(id) | 200 | 404 |
| EmployeController | POST /api/employes | create(dto) | 201 | 400 |
| EmployeController | PUT /api/employes/{id} | update(id, dto) | 200 | 400, 404 |
| EmployeController | DELETE /api/employes/{id} | deleteById(id) | 204 | 404, 409 |
| VehiculeController | GET /api/vehicules | findAll() | 200 | - |
| VehiculeController | GET /api/vehicules/{id} | findById(id) | 200 | 404 |
| VehiculeController | POST /api/vehicules | create(dto) | 201 | 400 |
| VehiculeController | PUT /api/vehicules/{id} | update(id, dto) | 200 | 400, 404 |
| VehiculeController | DELETE /api/vehicules/{id} | deleteById(id) | 204 | 404, 409 |
| EquipementController | GET /api/equipements | findAll() | 200 | - |
| EquipementController | GET /api/equipements/{id} | findById(id) | 200 | 404 |
| EquipementController | POST /api/equipements | create(dto) | 201 | 400 |
| EquipementController | PUT /api/equipements/{id} | update(id, dto) | 200 | 400, 404 |
| EquipementController | DELETE /api/equipements/{id} | deleteById(id) | 204 | 404, 409 |
| ClientController | GET /api/clients | findAll() | 200 | - |
| ClientController | GET /api/clients/{id} | findById(id) | 200 | 404 |
| ClientController | POST /api/clients | create(dto) | 201 | 400 |
| ClientController | PUT /api/clients/{id} | update(id, dto) | 200 | 400, 404 |
| ClientController | DELETE /api/clients/{id} | deleteById(id) | 204 | 404, 409 |
| ReservationController | GET /api/reservations | findAll() | 200 | - |
| ReservationController | GET /api/reservations/{id} | findById(id) | 200 | 404 |
| ReservationController | POST /api/reservations | create(dto) | 201 | 400 |
| ReservationController | PUT /api/reservations/{id} | update(id, dto) | 200 | 400, 404 |
| ReservationController | DELETE /api/reservations/{id} | deleteById(id) | 204 | 404, 409 |
| MaintenanceController | GET /api/maintenances | findAll() | 200 | - |
| MaintenanceController | GET /api/maintenances/{id} | findById(id) | 200 | 404 |
| MaintenanceController | POST /api/maintenances | create(dto) | 201 | 400 |
| MaintenanceController | PUT /api/maintenances/{id} | update(id, dto) | 200 | 400, 404 |
| MaintenanceController | DELETE /api/maintenances/{id} | deleteById(id) | 204 | 404, 409 |
| PaiementController | GET /api/paiements | findAll() | 200 | - |
| PaiementController | GET /api/paiements/{id} | findById(id) | 200 | 404 |
| PaiementController | POST /api/paiements | aucun | - | 405 |

409 : conflit avec les données existantes (ressource encore liée ou valeur déjà utilisée). Les routes d'affectation (Atelier 7) ne sont pas listées ici.

## B. Annotations Jackson

Avec les entités exposées directement, les associations demandent ces annotations :

| Association | Annotation | Justification |
|---|---|---|
| Contrat.paiements / Paiement.contrat | `@JsonManagedReference` / `@JsonBackReference` | Composition : les paiements sont créés dans le JSON du contrat |
| Contrat.reservation | `@JsonIgnore` | Côté inverse du 1-1 : évite la boucle Reservation ↔ Contrat |
| Agence.vehicules, Agence.employes | `@JsonIgnore` | Côté inverse : un véhicule ou un employé désigne son agence par son id |
| Vehicule.reservations, Client.reservations | `@JsonIgnore` | Côté inverse : la réservation désigne son client et son véhicule |
| Equipement.vehicules | `@JsonIgnore` | Côté inverse du N-N |

**Différence :** `@JsonBackReference` ignore le parent en sortie mais le **relie automatiquement** à l'enfant en entrée. `@JsonIgnore` ignore simplement le champ, en entrée comme en sortie.

**État actuel du code :** les contrôleurs échangent des DTO (chapitre 10). Les entités ne sont plus sérialisées, donc ces annotations n'y figurent pas. Deux conséquences :

- une association s'envoie par son identifiant : `"idAgence": 1` au lieu de `"agence": {"id": 1}` ;
- un identifiant envoyé à la création est ignoré (201 avec un nouvel id) au lieu d'être refusé (400), car le DTO n'a pas de champ identifiant.

## C. Postman et Swagger

| Outil | Apport | Exemple dans l'atelier |
|---|---|---|
| Postman | Tester : requêtes enregistrées, rejouables, avec assertions | Test « Statut 201 » sur le POST et mémorisation de `contratId` |
| Swagger UI | Documenter et explorer : générée depuis le code | Groupes « Contrats » et « Paiements » avec résumés et codes 200/404 |

Fichiers à importer dans Postman : `AutoLoc.postman_collection.json` et l'environnement `local.postman_environment.json`.
La collection s'exécute en entier et dans l'ordre : 58 requêtes, 61 assertions réussies (exécution avec Newman, l'outil en ligne de commande de Postman).

![Résultat des tests](captures/atelier5/06-tests-postman.png)

| Capture | Résultat |
|---|---|
| [Swagger UI](captures/atelier5/01-swagger-contrats-paiements.png) | Groupes, résumés et routes |
| [POST /contrats avec paiements](captures/atelier5/02-post-contrat-201.png) | 201 |
| [GET /contrats/9999](captures/atelier5/03-get-contrat-404.png) | 404 |
| [POST /agences sans nom](captures/atelier5/04-post-agence-400.png) | 400 |
| [DELETE /contrats/{id}](captures/atelier5/05-delete-contrat-204.png) | 204 |

## D. Anomalies SonarQube

| Règle | Explication | Correction |
|---|---|---|
| S4684 | Entité JPA exposée directement dans un contrôleur | Remplacée par des DTO (chapitre 10) |
| S1128 | Import inutile | Import supprimé |
| S1710 | `@ApiResponses({...})` inutile : `@ApiResponse` est répétable (39 occurrences) | `@ApiResponse` répétée directement |

Après correction, il ne reste aucune anomalie avec les règles par défaut de Sonar.

## E. Questions

1. **Qui reçoit les requêtes ?**
   Le `DispatcherServlet`. Il utilise le `HandlerMapping` pour trouver la méthode du contrôleur selon le verbe HTTP et l'URL.

2. **Pourquoi `ContratController` dépend de `IContratService` ?**
   Le contrôleur ne fait que recevoir et répondre. La logique est dans le service, et on dépend de l'interface pour pouvoir changer l'implémentation.

3. **Pourquoi 201, 204 et 404 ?**
   201 = ressource créée. 204 = supprimée, pas de corps à renvoyer. 404 car l'absence est une erreur du client (mauvais id), pas une panne du serveur (500) : `ResourceNotFoundException` est traduite par le `GlobalExceptionHandler`.

4. **Pourquoi `PaiementController` n'a que des GET ?**
   Un paiement appartient à son contrat : on le crée et le supprime via le Contrat. Un `POST /api/paiements` reçoit 405 Method Not Allowed.

5. **Risques des entités exposées et choix des annotations ?**
   On expose la structure de la base et des champs internes, et on risque des boucles JSON. `Contrat.paiements` utilise `@JsonManagedReference` car les paiements sont créés dans le JSON du contrat ; `Agence.vehicules` utilise `@JsonIgnore` car un véhicule est créé seul et désigne son agence par son id.
