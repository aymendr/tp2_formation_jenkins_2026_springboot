pipeline {
    agent{
        label 'docker'
    }

    tools {
        // Doit correspondre au nom exact déclaré dans Jenkins > Manage Jenkins > Tools > Maven
        maven 'maven3'
    }

    options {
        // Garde uniquement les 10 derniers builds pour éviter de saturer le disque
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timestamps()
    }

    stages {

        stage('Test') {
            steps {
                // Exécute les tests (si non déjà lancés) et publie les rapports XML Surefire
                sh 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Controle Couverture JaCoCo') {
            steps {
                sh 'mvn -B jacoco:check'
            }
        }        
        



        stage('Build & Package') {
            steps {
                sh 'mvn clean package'
            }
        }

        stage('Archive JAR') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar',
                                 fingerprint: true
            }
        }
    }

    post {
        success {
            echo 'Pipeline réussie : compilation, tests et archivage du JAR terminés.'
            archiveArtifacts artifacts: '**/target/site/jacoco/**', allowEmptyArchive: true
            mail(
                to: 'driraaymen@gmail.com',
                subject: "[Jenkins OK] ${env.JOB_NAME} ${env.BUILD_NUMBER}",
                body: """Le build a réussi détails: ${env.BUILD_URL}"""
            )
        }
        failure {
            echo 'La pipeline a échoué. Vérifiez les logs ou les rapports de tests.'
            mail(
                to: 'driraaymen@gmail.com',
                subject: "[Jenkins KO] ${env.JOB_NAME} ${env.BUILD_NUMBER}",
                body: """Le build a échoué détails: ${env.BUILD_URL}"""
            )            
        }
    }
}