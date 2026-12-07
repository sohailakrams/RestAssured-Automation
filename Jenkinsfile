pipeline {

    agent any

    tools {
        maven 'Maven'
        jdk 'JDK21'
    }

    options {
        // Retain the last 50 builds, logs, and archived reports for full history visibility
        buildDiscarder(logRotator(numToKeepStr: '50', artifactNumToKeepStr: '50'))
        timestamps()
    }

    stages {
        stage('Build & Test') {
            steps {
                bat 'mvn clean test'
            }
        }
    }

    // All reporting, archiving, and role-based email triggers run here
    post {
        always {
            // Publish Extent Report even when tests fail
            publishHTML(target: [
                allowMissing         : true,
                alwaysLinkToLastBuild: true,
                keepAll              : true,
                reportDir            : 'target',
                reportFiles          : 'AutomationReport.html',
                reportName           : 'Extent Report'
            ])

            // Archive the HTML report for direct download per build
            archiveArtifacts artifacts: 'target/AutomationReport.html', allowEmptyArchive: true

            // Publish JUnit/Surefire XML results for historical pass/fail trend charts
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
        }

        // SUCCESS: Stakeholders & Managers ONLY (Developers excluded)
        success {
            emailext(
                to: "${env.EMAIL_STAKEHOLDERS}, ${env.EMAIL_MANAGERS}",
                mimeType: 'text/html',
                subject: "[SUCCESS] ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
                body: """
                    <html>
                    <body style="font-family: Arial, sans-serif; color: #333;">
                        <h2 style="color: #2e7d32;">Build Successful</h2>
                        <p>The automated API test suite completed with all tests passing.</p>
                        <table border="1" cellpadding="6" cellspacing="0" style="border-collapse: collapse;">
                            <tr><td><b>Project</b></td><td>${env.JOB_NAME}</td></tr>
                            <tr><td><b>Build Number</b></td><td>#${env.BUILD_NUMBER}</td></tr>
                            <tr><td><b>Git Branch</b></td><td>${env.GIT_BRANCH ?: 'main'}</td></tr>
                            <tr><td><b>Status</b></td><td style="color: #2e7d32;"><b>SUCCESS</b></td></tr>
                        </table>
                        <p style="margin-top: 16px;">
                            <a href="${env.BUILD_URL}">View Build Details</a> |
                            <a href="${env.BUILD_URL}Extent_20Report/">View Extent Report</a>
                        </p>
                    </body>
                    </html>
                """
            )
        }

        // FAILURE: Developers ONLY (Stakeholders & Managers excluded)
        failure {
            emailext(
                to: "${env.EMAIL_DEVELOPERS}",
                recipientProviders: [developers(), culprits()],
                mimeType: 'text/html',
                attachLog: true,
                compressLog: true,
                subject: "[FAILURE] ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
                body: """
                    <html>
                    <body style="font-family: Arial, sans-serif; color: #333;">
                        <h2 style="color: #c62828;">Build Failed — Developer Action Required</h2>
                        <p>Build <b>#${env.BUILD_NUMBER}</b> failed. Review the console output, Extent Report, and attached build log.</p>
                        <table border="1" cellpadding="6" cellspacing="0" style="border-collapse: collapse;">
                            <tr><td><b>Project</b></td><td>${env.JOB_NAME}</td></tr>
                            <tr><td><b>Build Number</b></td><td>#${env.BUILD_NUMBER}</td></tr>
                            <tr><td><b>Git Branch</b></td><td>${env.GIT_BRANCH ?: 'main'}</td></tr>
                            <tr><td><b>Status</b></td><td style="color: #c62828;"><b>FAILURE</b></td></tr>
                        </table>
                        <p style="margin-top: 16px;">
                            <a href="${env.BUILD_URL}console">Inspect Console Output</a> |
                            <a href="${env.BUILD_URL}Extent_20Report/">View Extent Report</a> |
                            <a href="${env.BUILD_URL}testReport/">Inspect Test Results</a>
                        </p>
                    </body>
                    </html>
                """
            )
        }

        // UNSTABLE: Developers ONLY (covers test regressions when build status is marked UNSTABLE)
        unstable {
            emailext(
                to: "${env.EMAIL_DEVELOPERS}",
                recipientProviders: [developers(), culprits()],
                mimeType: 'text/html',
                subject: "[UNSTABLE] ${env.JOB_NAME} - Build #${env.BUILD_NUMBER}",
                body: """
                    <html>
                    <body style="font-family: Arial, sans-serif; color: #333;">
                        <h2 style="color: #ef6c00;">Build Unstable — Test Failures Detected</h2>
                        <p><b>Job:</b> ${env.JOB_NAME}<br/>
                           <b>Build:</b> #${env.BUILD_NUMBER}<br/>
                           <b>Git Branch:</b> ${env.GIT_BRANCH ?: 'main'}</p>
                        <p>
                            <a href="${env.BUILD_URL}Extent_20Report/">View Extent Report</a> |
                            <a href="${env.BUILD_URL}testReport/">Inspect Failed Tests</a>
                        </p>
                    </body>
                    </html>
                """
            )
        }
    }
}