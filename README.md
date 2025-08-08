# Application Web de Gestion des Locations d’Immeubles

## Aperçu
Cette application Spring Boot permet aux propriétaires, locataires et administrateurs de gérer l’ensemble du cycle de location d’un immeuble : création des bâtiments et des unités, recherche d’offres, contrats, paiements et relances automatiques. L’interface utilisateur est basée sur Thymeleaf et Bootstrap.

## Prérequis
- **JDK 21**
- **Maven** (le wrapper `mvnw` est fourni)
- **PostgreSQL**

Créez au préalable une base de données nommée `immobilier` et ajustez les paramètres de connexion si nécessaire.

## Configuration
Les propriétés par défaut se trouvent dans [`src/main/resources/application.properties`](src/main/resources/application.properties) :
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/immobilier
spring.datasource.username=postgres
spring.datasource.password=postgres
```
Adaptez ces valeurs à votre environnement (variables d’environnement ou fichier `application.properties`).

Par défaut, l’application démarre sur le port **8080**.

## Migrations de base de données
Le projet utilise **Flyway**. Placez vos scripts SQL dans `src/main/resources/db/migration` (ex. `V1__init.sql`). Les migrations sont exécutées automatiquement au démarrage de l’application. Pour les lancer manuellement :
```bash
./mvnw -Dflyway.url=jdbc:postgresql://localhost:5432/immobilier \
       -Dflyway.user=postgres \
       -Dflyway.password=postgres \
       flyway:migrate
```

## Lancement de l’application
```bash
# démarrage en mode développement
./mvnw spring-boot:run

# ou création du JAR exécutable
./mvnw clean package
java -jar target/diti4_examen_java-0.0.1-SNAPSHOT.jar
```

## Comptes par défaut
Lors du démarrage, trois comptes sont créés automatiquement :

| Rôle          | Email                | Mot de passe |
|---------------|----------------------|--------------|
| Administrateur| `admin@local`        | `admin`      |
| Propriétaire  | `proprietaire@local` | `proprietaire`|
| Locataire     | `locataire@local`    | `locataire`  |

Après authentification, vous êtes redirigé vers le tableau de bord principal.

## Tests
Les tests peuvent être exécutés avec :
```bash
./mvnw test
```

## Structure du projet
- `model/` : entités JPA (Immeuble, UniteLocation, Locataire, Contrat, Paiement, Utilisateur)
- `repository/` : interfaces Spring Data
- `service/` et `service/impl/` : logique métier
- `controller/` : API REST et pages MVC
- `templates/` : vues Thymeleaf et composants Bootstrap

## Licence
Projet académique à but pédagogique.
