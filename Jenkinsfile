pipeline {
  agent none
  tools {
    maven 'maven3'
  }
  options {
    timestamps()
    disableConcurrentBuilds()
  }

  stages {

    stage('clean test') {

      steps {
        sh '''
          mvn -B clean test
        '''
      }
      post {
        always {
          junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
        }
      }
    }

    stage('package') {
      steps {
        sh 'mvn -B -DskipTests package'
      }
      post {
        success {
          archiveArtifacts artifacts: '**/target/*.jar', fingerprint: true
        }
      }
    }
  }
}