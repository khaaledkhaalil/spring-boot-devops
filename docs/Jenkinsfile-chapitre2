// =====================================================================
//  Jenkinsfile - Chapitre 2 / Atelier 2 (Intégration continue)
//  A placer à la racine du dépôt sous le nom "Jenkinsfile" pour l'atelier 2.
//  (Au Chapitre 3, il est remplacé par le Jenkinsfile CI/CD complet.)
//  Pipeline : Git -> Jenkins -> Checkout -> Maven Compile -> SUCCESS
// =====================================================================
pipeline {
    agent any

    triggers {
        cron('H/2 * * * *')   // test du déclenchement périodique : toutes les 2 minutes
        githubPush()          // test du déclenchement par Webhook GitHub
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Compile') {
            steps {
                sh 'mvn -B clean compile'
            }
        }
    }

    post {
        success { echo 'Compilation réussie : BUILD SUCCESS' }
    }
}
