pipeline {
  agent none

  options {
    timestamps()
    disableConcurrentBuilds()
  }

  stages {
    stage('Checkout') {
      agent any
      steps {
        checkout scm
      }
    }

    stage('clean test') {
      agent {
        docker {
          image 'maven:3.9-eclipse-temurin-17'
        }
      }
      steps {
        sh '''
          java -version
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
      agent {
        docker {
          image 'maven:3.9-eclipse-temurin-17'
        }
      }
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