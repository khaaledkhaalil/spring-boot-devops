// =====================================================================
//  Jenkinsfile - spring-boot-devops
//  Chapitre 2 (CI)  : Checkout -> Compile -> Test
//  Chapitre 3 (CD)  : Docker Build -> Docker Push -> MySQL -> Déploiement backend-app -> Vérification
//
//  Prérequis Jenkins :
//   - Credentials "docker-registry-creds" (Username with password) pour le registre privé
//   - L'utilisateur jenkins appartient au groupe docker (sudo usermod -aG docker jenkins)
// =====================================================================
pipeline {
    agent any

    // Déclenchement automatique via Webhook GitHub (le cron 2 min est dans la version Chapitre 2)
    triggers {
        githubPush()
    }

    environment {
        IMAGE_NAME     = 'backend-app'
        IMAGE_TAG      = 'latest'
        REGISTRY       = 'localhost:5000'
        REGISTRY_IMAGE = "${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"
        DOCKER_NETWORK = 'devops-net'
        DB_NAME        = 'test_db'
        DB_PASSWORD    = 'root'
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {

        stage('Checkout') {
            steps {
                // Récupère le code depuis le dépôt Git configuré dans le job (Pipeline script from SCM)
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Build & Test Maven') {
            steps {
                sh 'mvn -B package'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} ."
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'docker-registry-creds',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh '''
                        echo "$REG_PASS" | docker login $REGISTRY -u "$REG_USER" --password-stdin
                        docker tag $IMAGE_NAME:$IMAGE_TAG $REGISTRY_IMAGE
                        docker push $REGISTRY_IMAGE
                    '''
                }
            }
        }

        stage('Déploiement MySQL') {
            steps {
                sh '''
                    docker network inspect $DOCKER_NETWORK >/dev/null 2>&1 || docker network create $DOCKER_NETWORK

                    if [ "$(docker ps -aq -f name=^mysql$)" ]; then
                        echo "Conteneur mysql déjà présent -> démarrage"
                        docker start mysql
                    else
                        docker run -d --name mysql \
                          --network $DOCKER_NETWORK \
                          -e MYSQL_ROOT_PASSWORD=$DB_PASSWORD \
                          -e MYSQL_DATABASE=$DB_NAME \
                          -v mysql-data:/var/lib/mysql \
                          -p 3306:3306 \
                          mysql:8.0
                    fi

                    echo "Attente de MySQL..."
                    for i in $(seq 1 30); do
                        docker exec mysql mysqladmin ping -uroot -p$DB_PASSWORD --silent && break
                        sleep 3
                    done
                '''
            }
        }

        stage('Déploiement backend-app') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'docker-registry-creds',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh '''
                        # 1) arrêter et supprimer l'ancien conteneur s'il existe
                        docker rm -f backend-app 2>/dev/null || true

                        # 2) récupérer l'image publiée dans le registre privé
                        echo "$REG_PASS" | docker login $REGISTRY -u "$REG_USER" --password-stdin
                        docker pull $REGISTRY_IMAGE

                        # 3) lancer le nouveau conteneur
                        docker run -d --name backend-app --restart unless-stopped \
                          --network $DOCKER_NETWORK \
                          -p 8090:8080 \
                          -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/$DB_NAME?createDatabaseIfNotExist=true" \
                          -e SPRING_DATASOURCE_USERNAME=root \
                          -e SPRING_DATASOURCE_PASSWORD=$DB_PASSWORD \
                          $REGISTRY_IMAGE
                    '''
                }
            }
        }

        stage('Vérification') {
            steps {
                sh '''
                    for i in $(seq 1 40); do
                        docker logs backend-app 2>&1 | grep -q "Started BackendApplication" && break
                        sleep 3
                    done
                    docker ps
                    docker logs backend-app
                    docker logs backend-app 2>&1 | grep -q "Started BackendApplication"
                '''
            }
        }
    }

    post {
        success { echo 'Pipeline CI/CD terminé avec succès : backend-app est déployé (port 8090).' }
        failure { echo 'Échec du pipeline : consulter la Console Output.' }
        always  { sh "docker logout ${REGISTRY} || true" }
    }
}
