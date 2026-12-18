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
        stage("build & SonarQube analysis") {
            agent any
            steps {
              withSonarQubeEnv('sonarqube') {
                sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                -Dsonar.projectKey=tp2_formation_jenkins_2026 \
                -Dsonar.host.url="$SONAR_HOST_URL" \
                -Dsonar.token="squ_3ac43f4fd0c3c38e7ed7b79493b4f9f458fd2f04"'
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
      
        stage('Deploy JAR') {
            steps {
            sh '''
                set -e
                DEPLOY_DIR="/home/jenkins/deployments/webapp"
                mkdir -p "$DEPLOY_DIR"
                cp target/*.jar "$DEPLOY_DIR/webapp-${BUILD_NUMBER}.jar"
                ln -sfn "$DEPLOY_DIR/webapp-${BUILD_NUMBER}.jar" "$DEPLOY_DIR/webapp-current.jar"

                PIDS=$(ps -eo pid,args | grep "[w]ebapp-current.jar" | awk '{print $1}' || true)
                if [ -n "$PIDS" ]; then
                kill $PIDS || true
                sleep 2
                fi

                JENKINS_NODE_COOKIE=dontKillMe HUDSON_SERVER_COOKIE=dontKillMe \
                nohup java -jar "$DEPLOY_DIR/webapp-current.jar" > "$DEPLOY_DIR/webapp.log" 2>&1 < /dev/null &
                sleep 5

                ps -eo pid,args | grep "[w]ebapp-current.jar"
                tail -n 20 "$DEPLOY_DIR/webapp.log" || true
            '''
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