# Chapitre 10 — DTO avec MapStruct (activité AutoLoc)

## A. Ce qui a été fait

| Scénario | DTO | Mapper (MapStruct) | Service | Endpoints |
|---|---|---|---|---|
| 1 — Clients | `ClientRequestDTO` (nom, prénom, email, téléphone), `ClientResponseDTO` (idClient, nom, prénom, téléphone) | `ClientMapper` | `ClientServiceImpl` : `create`, `findById` | `POST /api/clients`, `GET /api/clients/{id}` |
| 2 — Réservations | `ReservationResponseDTO` (id, dates, statut, nom/prénom du client, marque/modèle/immatriculation du véhicule) | `ReservationMapper` | `ReservationServiceImpl` : `findAll`, `findByClientId` | `GET /api/reservations`, `GET /api/reservations/client/{idClient}` |

Le mapper est une **interface** : MapStruct génère `ClientMapperImpl` et `ReservationMapperImpl` (des `@Component`) à la compilation.
Avec `unmappedTargetPolicy = ERROR`, un champ oublié fait échouer la compilation au lieu d'être ignoré en silence.

Changements sur l'entité `Client` : `email`, `telephone` et `numPermis` deviennent facultatifs (`NULL` autorisé), car l'API de création ne reçoit plus que 4 champs.
La `dateInscription` est posée par le serveur (`LocalDate.now()`).

## B. Base de données existante

`ddl-auto=update` n'enlève pas un `NOT NULL` déjà présent. Si la table `client` existe déjà, exécuter une fois :

```sql
ALTER TABLE client MODIFY email VARCHAR(100) NULL;
ALTER TABLE client MODIFY telephone VARCHAR(20) NULL;
ALTER TABLE client MODIFY num_permis VARCHAR(30) NULL;
```

(ou supprimer la base `autoloc_db` : elle est recréée au démarrage).

## C. Tests à réaliser (Swagger UI : http://localhost:8081/api/swagger-ui.html, ou curl)

### Scénario 1

1. Client avec toutes les informations → **201**
```bash
curl -i -X POST http://localhost:8081/api/clients -H "Content-Type: application/json" \
  -d '{"nom":"Trabelsi","prenom":"Amine","email":"amine@mail.tn","telephone":"22000000"}'
```
Réponse attendue (pas d'email, pas de numPermis, pas de date) :
```json
{ "idClient": 1, "nom": "Trabelsi", "prenom": "Amine", "telephone": "22000000" }
```

2. Client sans email ni téléphone → **201**
```bash
curl -i -X POST http://localhost:8081/api/clients -H "Content-Type: application/json" \
  -d '{"nom":"Ben Salah","prenom":"Sarra"}'
```
```json
{ "idClient": 2, "nom": "Ben Salah", "prenom": "Sarra", "telephone": null }
```

3. Consulter par identifiant → **200** (et **404** si l'id n'existe pas)
```bash
curl -i http://localhost:8081/api/clients/1
curl -i http://localhost:8081/api/clients/9999
```

Cas refusés → **400** : `{"nom":"","prenom":"Amine"}` (nom obligatoire), `{"nom":"A","prenom":"B","telephone":"123"}` (téléphone invalide), `{"nom":"A","prenom":"B","email":"pas-un-email"}`.

### Scénario 2

Créer d'abord un véhicule, puis une réservation (le DTO de création reçoit les identifiants, pas des objets imbriqués) :
```bash
curl -i -X POST http://localhost:8081/api/reservations -H "Content-Type: application/json" \
  -d '{"dateDebut":"2026-12-10","dateFin":"2026-12-15","idClient":1,"idVehicule":1}'
```

1. Toutes les réservations → **200**
```bash
curl -i http://localhost:8081/api/reservations
```
2. Réservations d'un client → **200** (liste vide si le client n'a rien réservé, **404** si le client n'existe pas)
```bash
curl -i http://localhost:8081/api/reservations/client/1
```
3. Vérifier que le JSON ne contient **pas** d'objet `client` ni `vehicule` :
```json
[
  {
    "idReservation": 1,
    "dateDebut": "2026-12-10",
    "dateFin": "2026-12-15",
    "statut": "EN_ATTENTE",
    "nomClient": "Trabelsi",
    "prenomClient": "Amine",
    "marque": "Toyota",
    "modele": "Yaris",
    "immatriculation": "123 TUN 4567"
  }
]
```

## D. Lien avec le cours

- **SRP** : l'entité change quand la base change, le DTO quand le contrat de l'API change.
- **ISP** : chaque DTO ne contient que les champs utiles à son cas d'usage.
- **Patrons** : `*DTO` = Transfer Object ; le mapper = Adapter / Assembler (il assemble la réservation, le client et le véhicule dans un seul DTO).
