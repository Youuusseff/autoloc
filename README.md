# AutoLoc

AutoLoc is a Spring Boot REST API for managing a vehicle rental business across agencies. The current project includes persistence models, repositories, service classes, and CRUD endpoints for the main rental operations.

## Current features

- Manage vehicles and their agency, equipment, maintenance, and reservation relationships.
- Manage agencies, employees, clients, reservations, contracts, payments, equipment, and maintenance records.
- Create, list, retrieve, update, and delete records through REST endpoints.
- Initialize three example vehicles on startup when the vehicle table is empty.
- Expose generated API documentation through Springdoc OpenAPI.

Authentication, authorization, a client-facing interface, and complete rental workflows are not present in the current codebase.

## Technology

- Java 17
- Spring Boot 4.1.0
- Spring Web MVC
- Spring Data JPA / Hibernate
- MySQL Connector/J
- Lombok
- Springdoc OpenAPI UI
- Maven Wrapper

## Requirements

- JDK 17 or newer
- MySQL server
- Maven is optional; the included Maven Wrapper can be used instead

## Configuration

The default configuration is in `src/main/resources/application.properties` and activates the `dev` profile. By default, the application connects to:

```text
URL:      jdbc:mysql://127.0.0.1:3306/autoloc?createDatabaseIfNotExist=true
Username: root
Password: (empty)
Port:     8081
```

Update `spring.datasource.url`, `spring.datasource.username`, and `spring.datasource.password` for your local MySQL setup. Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`; use an appropriately managed schema configuration for deployments.

## Run the application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8081`.

## REST endpoints

Each resource currently supports the standard CRUD operations:

| Resource | Base path |
|---|---|
| Vehicles | `/api/vehicules` |
| Agencies | `/api/agences` |
| Clients | `/api/clients` |
| Employees | `/api/employes` |
| Reservations | `/api/reservations` |
| Contracts | `/api/contrats` |
| Payments | `/api/paiements` |
| Equipment | `/api/equipements` |
| Maintenance | `/api/maintenances` |

For each base path, `GET` lists records, `GET /{id}` retrieves one record, `POST` creates a record, `PUT /{id}` updates it, and `DELETE /{id}` removes it. Request and response bodies use JSON. For example:

```text
GET    http://localhost:8081/api/vehicules
GET    http://localhost:8081/api/vehicules/1
POST   http://localhost:8081/api/vehicules
PUT    http://localhost:8081/api/vehicules/1
DELETE http://localhost:8081/api/vehicules/1
```

The controllers return `404 Not Found` when an item is requested, updated, or deleted by an unknown ID; successful deletes return `204 No Content`.

## API documentation

Springdoc OpenAPI UI is included. When the application is running, try:

```text
http://localhost:8081/swagger-ui/index.html
```

The OpenAPI document is typically available at `/v3/api-docs`.

## Project layout

```text
src/main/java/tn/esprit/autoloc/
├── config/       Startup data initialization
├── controller/   REST endpoints
├── domain/       JPA entities, enums, and service classes
├── repository/   Spring Data repositories
└── AutolocApplication.java
src/main/resources/
└── application*.properties
src/test/java/    Unit tests and optional application context test
```

## Build

```powershell
.\mvnw.cmd package
```

## Tests unitaires

Les tests utilisent JUnit Jupiter et Mockito, fournis par les dépendances de test Spring Boot existantes. Ils ne démarrent ni Spring, ni serveur HTTP, ni MySQL : les repositories et les services appelés sont simulés.

```bash
# Tests seuls (Linux/macOS)
sh ./mvnw test

# Même vérification que Jenkins : nettoyage, tests et construction du JAR
sh ./mvnw --batch-mode --no-transfer-progress clean verify
```

Sous Windows : `mvnw.cmd test` ou `mvnw.cmd --batch-mode --no-transfer-progress clean verify`.

La suite comprend 155 tests répartis dans 19 classes :

| Couche | Couverture |
|---|---|
| Neuf services | Création, modification, liste remplie/vide, recherche existante/absente, suppression et propagation d'une erreur de persistance |
| Neuf contrôleurs | Réponses 200/204/404, corps retourné, priorité de l'identifiant de l'URL sur celui du corps, absence de modification/suppression pour une ressource inconnue |
| Initialisation | Trois véhicules de démonstration si la base est vide ; aucune insertion si elle contient déjà des données |

Les tests des contrôleurs appellent directement les méthodes Java ; ils ne vérifient pas le routage HTTP, la sérialisation JSON ou les relations JPA. Les rapports XML et texte sont générés dans `target/surefire-reports/`. Maven échoue si aucun test n'est détecté.

Le test de démarrage existant est conservé dans `AutolocApplicationIT`. Il est exclu de la suite unitaire par la convention de nommage Surefire et se lance explicitement avec une base MySQL de test configurée :

```bash
sh ./mvnw -Dtest=AutolocApplicationIT test
```

Ce test démarre le contexte complet, y compris l'initialisation des données. Utiliser une base dédiée aux tests via les variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` et `SPRING_DATASOURCE_PASSWORD`.

## Exécution dans Jenkins

Le `Jenkinsfile` à la racine fournit un pipeline déclaratif pour Linux/macOS ou Windows. Il exécute `clean verify`, puis publie les rapports JUnit même si les tests échouent. Un échec de test fait échouer le build ; l'absence de rapports est également une erreur.

Pour l'utiliser :

1. Versionner et pousser les changements dans votre dépôt Git.
2. Dans Jenkins, créer un job **Pipeline** avec **Pipeline script from SCM** (ou un **Multibranch Pipeline**), sélectionner le dépôt et la branche, puis indiquer `Jenkinsfile` comme chemin du script.
3. Utiliser un agent avec Git, un JDK 17 ou supérieur et `JAVA_HOME` correctement configuré. Maven est téléchargé par le wrapper ; MySQL n'est pas nécessaire pour ce pipeline. Sur Unix, le wrapper peut utiliser `curl` ou `wget` pour télécharger Maven, avec un repli sur le JDK.
4. Installer les plugins Jenkins Pipeline et JUnit, puis lancer **Build Now**. Les résultats apparaissent dans **Test Result**. Un webhook peut ensuite déclencher le job à chaque push.

L'agent doit pouvoir accéder aux dépôts Maven lors du premier téléchargement. Aucun nom d'installation JDK/Maven propre à un serveur Jenkins n'est imposé dans le pipeline.
