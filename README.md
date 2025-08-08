# Application de Gestion des Locations d’Immeubles

Ce dépôt contient le squelette d’une application Spring Boot destinée à la gestion des locations d’immeubles.

## Lancer l’application
1. Assurez-vous d’avoir **JDK 17** et **Maven** installés.
2. Configurez une base de données PostgreSQL accessible via `jdbc:postgresql://localhost:5432/immobilier` avec l’utilisateur `postgres`/`postgres`.
3. Exécutez :
   ```bash
   ./mvnw spring-boot:run
   ```
4. L’application démarre sur [http://localhost:8080](http://localhost:8080) et affiche le tableau de bord.

## Comptes par défaut
Au démarrage, trois comptes sont créés automatiquement :

| Rôle | Email | Mot de passe |
|------|------------------|--------------|
| ADMIN | admin@demo.com | password |
| OWNER | owner@demo.com | password |
| TENANT | tenant@demo.com | password |



## Migrations de base de données
Le projet utilise **Flyway**. Placez vos scripts SQL dans `src/main/resources/db/migration` (ex. `V1__init.sql`). Les migrations sont exécutées automatiquement au démarrage de l’application. Pour les lancer manuellement :
```bash
./mvnw -Dflyway.url=jdbc:postgresql://localhost:5432/immobilier \
       -Dflyway.user=postgres \
       -Dflyway.password=root \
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
