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


## Tests
Les tests peuvent être lancés avec :
```bash
./mvnw test
```

_Note : dans un environnement sans accès Internet, Maven peut échouer à télécharger les dépendances._
