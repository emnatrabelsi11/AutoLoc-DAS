# Atelier 4 — Couche Service, IoC et injection de dépendances

## A. Modes d'injection comparés

| Critère | Constructeur | Attribut (`@Autowired`) |
|---|---|---|
| Champ `final` possible | Oui | Non |
| Dépendance visible dans la signature de la classe | Oui, paramètre du constructeur | Non, cachée dans la classe |
| Utilisable avec `new` hors conteneur sans dépendance `null` | Oui, le constructeur exige le repository | Non, le champ reste `null` |
| L'application démarre | Oui | Oui |
| Signalé par SonarQube | Non | Oui (S6813) : « Remove this field injection and use constructor injection instead » |

**Choix retenu :** injection par constructeur (`@RequiredArgsConstructor` et champs `final`).

## B. Services

Chaque service est annoté `@Service`. Les mappers et plusieurs repositories ont été ajoutés dans les ateliers suivants (DTO et affectations).

| Service | Dépendances injectées | Mode | Justification |
|---|---|---|---|
| AgenceServiceImpl | IAgenceRepository, AgenceMapper | Constructeur | CRUD des agences |
| EmployeServiceImpl | IEmployeRepository, IAgenceRepository, EmployeMapper | Constructeur | CRUD des employés ; charge l'agence de l'employé |
| VehiculeServiceImpl | IVehiculeRepository, IAgenceRepository, IEquipementRepository, IMaintenanceRepository, VehiculeMapper | Constructeur | CRUD des véhicules ; charge l'agence et les équipements, crée une maintenance |
| EquipementServiceImpl | IEquipementRepository, EquipementMapper | Constructeur | CRUD des équipements |
| ClientServiceImpl | IClientRepository, ClientMapper | Constructeur | CRUD des clients |
| ReservationServiceImpl | IReservationRepository, IClientRepository, IVehiculeRepository, IContratRepository, ReservationMapper | Constructeur | CRUD des réservations ; charge le client et le véhicule, crée le contrat associé |
| ContratServiceImpl | IContratRepository, IReservationRepository, ContratMapper | Constructeur | CRUD des contrats ; affecte un contrat à une réservation |
| PaiementServiceImpl | IPaiementRepository, PaiementMapper | Constructeur | Lecture seule des paiements |
| MaintenanceServiceImpl | IMaintenanceRepository, IVehiculeRepository, MaintenanceMapper | Constructeur | CRUD des maintenances ; charge le véhicule |

Aucun service n'injecte un autre service : pas de dépendance circulaire possible entre eux.

### Règles de gestion

| Entité | Règle | Où elle est appliquée |
|---|---|---|
| Agence, Employe, Equipement, Client | Attributs obligatoires non vides | `@NotBlank` / `@NotNull` sur le DTO de requête |
| Vehicule, Contrat | Tarif journalier et montant total non négatifs | `@PositiveOrZero` sur le DTO de requête |
| Reservation, Maintenance | Date de fin non antérieure à la date de début | `verifierDates` dans le service (`IllegalArgumentException`) |
| Paiement | Lecture seule | `IPaiementService` n'a que `findById` et `findAll` |
| Toutes | Pas d'identifiant à la création | Le DTO de requête n'a pas de champ identifiant : `save` fait toujours un `INSERT` |
| Toutes | Ressource absente | `ResourceNotFoundException` dans `findById`, `update` et `deleteById` |

L'email du client est facultatif dans notre modèle ; il n'est donc pas contrôlé comme obligatoire.

## C. Messages d'erreur

| Message | Exception | Cause | Correction |
|---|---|---|---|
| 1. Bean `IContratService` introuvable | `NoSuchBeanDefinitionException` | `@Service` oublié sur `ContratServiceImpl`, ou classe hors du package `tn.esprit.autoloc` | Ajouter `@Service`, ou déplacer la classe dans le package scanné |
| 2. Deux beans trouvés | `NoUniqueBeanDefinitionException` | Deux classes implémentent le même type | `@Primary` sur la classe à prendre par défaut, ou `@Qualifier("nom")` sur le paramètre du constructeur |
| 3. Dépendance circulaire | `BeanCurrentlyInCreationException` | Deux services s'injectent mutuellement : chaque constructeur exige l'autre objet déjà créé | Injecter le repository au lieu du service, ou mettre la logique commune dans un troisième service |

Les trois erreurs ont été reproduites sur une copie temporaire du projet :

- [Message 1 : bean introuvable](captures/atelier4/06-erreur-bean-introuvable.png)
- [Message 2 : deux beans](captures/atelier4/07-erreur-deux-beans.png)
- [Message 3 : dépendance circulaire](captures/atelier4/08-erreur-dependance-circulaire.png)

## D. Anomalies SonarQube for IDE

| Règle | Explication | Correction |
|---|---|---|
| S6813 | Injection par attribut : dépendance cachée, champ non `final` | Retour à l'injection par constructeur |
| S112 | `throw new RuntimeException(...)` : exception générique, l'appelant ne peut pas distinguer l'erreur | Remplacée par `ResourceNotFoundException` |
| S1128 | Import `Autowired` inutile après l'expérience | Import supprimé |

Remarque : avec sonar-java 8.46, S112 n'est pas signalée pour `orElseThrow(() -> new RuntimeException(...))`, seulement pour une instruction `throw`.

[Résultat de l'analyse](captures/atelier4/09-sonar-experiences.png)

## E. Questions de compréhension

1. **Où est le `new` de `ContratServiceImpl` et qui l'exécute ?**
   Il n'y en a pas dans notre code : le conteneur Spring appelle le constructeur au démarrage, après avoir détecté `@Service`, et lui fournit les dépendances.

2. **Pourquoi le contrôleur dépend de `IContratService` et non de `ContratServiceImpl` ?**
   Pour dépendre d'une abstraction : on peut changer l'implémentation sans modifier le contrôleur.

3. **Pourquoi un service singleton doit rester sans état ?**
   Une seule instance est partagée par toutes les requêtes. Exemple de bug : avec un attribut `contratCourant`, la requête de B remplace le contrat de A, et A modifie le contrat de B.

4. **Pourquoi `update` charge l'entité avant `save` ?**
   Pour ne modifier que les champs voulus. Passer directement l'objet reçu écraserait toutes les colonnes et, avec orphanRemoval, pourrait supprimer les paiements.

5. **Différences et `IPaiementService` :**
   - `@Component` se place sur une classe détectée par le scan. `@Bean` se place sur une méthode d'une classe `@Configuration`, par exemple pour une classe de bibliothèque qu'on ne peut pas annoter (`OpenApiConfig`).
   - `@Primary` désigne le bean choisi par défaut, sur la classe. `@Qualifier` choisit un bean par son nom, à l'endroit de l'injection.
   - Un paiement dépend de son contrat (composition) : on le crée et le supprime via le Contrat. Le service paiement fait donc seulement de la lecture.

## Captures Swagger

1. [Agence sans nom : 400](captures/atelier4/01-agence-nom-vide-400.png)
2. [Contrat avec montant négatif : 400](captures/atelier4/02-contrat-montant-negatif-400.png)
3. [Réservation avec dates incohérentes : 400](captures/atelier4/03-reservation-dates-incoherentes-400.png)
4. [Maintenance avec dates incohérentes : 400](captures/atelier4/04-maintenance-dates-incoherentes-400.png)
5. [Suppression d'un contrat inexistant : 404](captures/atelier4/05-delete-contrat-inexistant-404.png)
