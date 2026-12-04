pipeline {
    agent any

    tools {
        jdk 'JDK 25'
    }

    stages {

        stage('Build and Test') {
            steps {
                bat 'java -version'
                bat 'if exist reports\\AutomationReport.html del /q reports\\AutomationReport.html'
                bat 'mvn clean test'
            }
        }

    }

    post {
        always {
            archiveArtifacts artifacts: 'reports/AutomationReport.html', fingerprint: true
        }
    }
}