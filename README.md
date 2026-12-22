# Gestion Agricole

Application web de gestion d'exploitations agricoles : parcelles, cultures, travaux, récoltes et stocks.
Elle est construite en microservices.

Spring Boot 4.2.0, Spring Cloud 2026.0.1, Java 21, Maven, Kafka 4.4.0.

| Projet | Port | Base | Rôle |
|---|---|---|---|
| discovery-service | 8761 | | Annuaire Eureka |
| config-service | 8888 | | Configuration de tous les services (`src/main/resources/config-repo`) |
| gateway-service | 8080 | | Point d'entrée unique, vérification du JWT, routage `lb://` |
| user-service | 8081 | db_user | Comptes, connexion, émission du JWT |
| exploitation-service | 8082 | db_exploitation | Exploitations, parcelles |
| culture-service | 8083 | db_culture | Cultures, travaux |
| recolte-service | 8084 | db_recolte | Récoltes |
| stock-service | 8085 | db_stock | Stocks, mouvements |
| web-ui | 8090 | | Pages Thymeleaf, cliente de la passerelle |

Chaque dossier est un projet Maven indépendant. Le `pom.xml` racine ne sert qu'à tout construire en une commande.

## Démarrer (Windows)

1. Démarrer MySQL (XAMPP). Les ports 8080 à 8090, 8761, 8888 et 9092 doivent être libres.
2. `mvn -T 1C package` (construit et teste ; ni MySQL ni Kafka ne sont nécessaires)
3. `demarrer.cmd` (télécharge Kafka dans `.outils` s'il n'y est pas ; journaux dans `logs/`)
4. Ouvrir http://localhost:8090 — comptes de démonstration : mot de passe `agri2026`
5. `arreter.cmd`

Les bases `db_*` sont créées automatiquement. Pour repartir de zéro, supprimer les cinq bases **et** `.outils/kafka-data`
ensemble : les services se réfèrent entre eux par identifiants.

Avec Docker (pas encore essayé) : `mvn package`, puis `docker compose up --build`.

## Événements Kafka

| Sujet | Événement | Émetteur | Abonnés |
|---|---|---|---|
| recoltes | RecolteEnregistree | recolte | stock (entrée), culture (statut Récoltée) |
| recoltes | RecolteAnnulee | recolte | stock (tente le retrait) |
| annulations | AnnulationConfirmee | stock | recolte (suppression), culture (retour En cours) |
| annulations | AnnulationRefusee | stock | recolte (rétablie, avec le motif) |
| cultures | CultureEnregistree, CultureSupprimee | culture | exploitation |
| parcelles | ParcelleModifiee | exploitation | culture (copie du code) |

## Choix techniques

- **AnnulationConfirmee** complète la Saga : la récolte reste « Annulation en cours » jusqu'à la réponse du stock.
- **Sujets `cultures` et `parcelles`** : ils remplacent les clés étrangères entre deux bases (une parcelle cultivée ne peut
  pas être supprimée) et tiennent à jour la copie du code de parcelle.
- **Mouvement de stock avec référence unique** : Kafka peut livrer un événement deux fois, il n'est appliqué qu'une fois.
- **L'identifiant de connexion n'est pas modifiable** : c'est la référence d'un utilisateur dans les autres bases.
- **Dialecte MariaDB par défaut** : XAMPP fournit MariaDB 10.4, pas MySQL. Pour MySQL 8 : `DB_DIALECT=org.hibernate.dialect.MySQLDialect`.

## Limites connues

- culture-service ne vérifie pas que le responsable d'un travail existe (l'interface ne propose que des comptes réels).
- Un rôle modifié ou un compte désactivé prend effet à la connexion suivante (jeton valable 8 h, `app.jwt.duree`).
- En production : définir `JWT_SECRET` et `DB_PASSWORD`, et `DEMO_DATA=false` (compte initial `admin` / `admin123`, à changer).
