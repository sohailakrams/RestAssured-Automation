pipeline {
    agent any

    tools {
        jdk 'JDK 25'
    }

    stages {

        stage('Build and Test') {
            steps {
                bat 'java -version'
                bat 'mvn clean test'
            }
        }

    }

    post {
        always {
            archiveArtifacts artifacts: 'target/AutomationReport.html', fingerprint: true
        }
    }
}