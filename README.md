# spring-boot-devops

Backend Spring Boot (Java 17, Maven, MySQL) issu du projet *DevOps-AppGestionDesProjets*, utilisé pour les ateliers du module DevOps (ESPRIT) :

- **Chapitre 2** : intégration continue avec Jenkins (Checkout → Maven Compile → SUCCESS)
- **Chapitre 3** : livraison continue avec Docker (Build & Test → Docker Build → Docker Push → MySQL → backend-app → logs)

## Structure

```
spring-boot-devops/
├── src/
├── pom.xml
├── Dockerfile
├── Jenkinsfile
└── README.md
```

## Pipeline

```
Git → Jenkins → Build & Test Maven → Docker Build → Docker Push → Déploiement MySQL → Déploiement backend-app → Vérification (docker ps / docker logs)
```

## Commandes Docker utilisées

| Étape | Commande |
|---|---|
| Construction de l'image | `docker build -t backend-app:latest .` |
| Authentification au registre | `docker login localhost:5000 -u $REG_USER --password-stdin` (Credentials Jenkins `docker-registry-creds`) |
| Tag + publication | `docker tag backend-app:latest localhost:5000/backend-app:latest` puis `docker push localhost:5000/backend-app:latest` |
| Réseau | `docker network create devops-net` |
| MySQL | `docker run -d --name mysql --network devops-net -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=test_db -v mysql-data:/var/lib/mysql -p 3306:3306 mysql:8.0` |
| Suppression ancien backend | `docker rm -f backend-app` |
| Récupération image | `docker pull localhost:5000/backend-app:latest` |
| Lancement backend | `docker run -d --name backend-app --network devops-net -p 8090:8080 -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true ... localhost:5000/backend-app:latest` |
| Vérification | `docker ps` et `docker logs backend-app` |

## Lancer en local (sans Jenkins)

```bash
mvn clean package
docker build -t backend-app:latest .
docker network create devops-net
docker run -d --name mysql --network devops-net -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=test_db mysql:8.0
docker run -d --name backend-app --network devops-net -p 8090:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" backend-app:latest
curl http://localhost:8090/equipe/all
```

Les tests (`mvn test`) utilisent une base H2 en mémoire (`src/test/resources/application.properties`), ils n'ont donc pas besoin de MySQL.
- Test webhook : 07/12/2026 14:22
