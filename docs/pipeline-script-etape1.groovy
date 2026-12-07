// Chapitre 2 - Atelier 2 - Étape 1
// A coller dans Jenkins : New Item > Pipeline > Definition = "Pipeline script"
// Remplacer l'URL par celle de VOTRE dépôt GitHub.
pipeline {
    agent any
    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: 'https://github.com/khaaledkhaalil/spring-boot-devops.git'
            }
        }
        stage('Compile') {
            steps {
                sh 'mvn -B compile'
            }
        }
    }
}
