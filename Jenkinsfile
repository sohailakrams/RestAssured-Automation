pipeline {

    agent any

    tools {
        maven 'Maven'
        jdk 'JDK21'
    }

    options {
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

    post {
        always {
            publishHTML(target: [
                allowMissing         : true,
                alwaysLinkToLastBuild: true,
                keepAll              : true,
                reportDir            : 'target',
                reportFiles          : 'AutomationReport.html',
                reportName           : 'Extent Report'
            ])

            archiveArtifacts artifacts: 'target/AutomationReport.html', allowEmptyArchive: true
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
        }

        // SUCCESS: Stakeholders & Managers ONLY
        success {
            emailext(
                to: "${env.EMAIL_STAKEHOLDERS}, ${env.EMAIL_MANAGERS}",
                mimeType: 'text/html',
                subject: "✅ [PASSED] ${env.JOB_NAME} — Build #${env.BUILD_NUMBER}",
                body: buildEmailHtml(
                    headerBg       : '#15803d',
                    badgeBg        : '#dcfce7',
                    badgeColor     : '#166534',
                    statusLabel    : 'PASSED',
                    title          : 'Build & Test Suite Passed',
                    greeting       : 'Hello Team,',
                    summary        : 'Great news — the automated API test suite finished running and all checks passed with no issues detected.',
                    primaryLabel   : 'View Extent Report',
                    primaryUrl     : "${env.BUILD_URL}Extent_20Report/",
                    secondaryLabel : 'View Build Details',
                    secondaryUrl   : "${env.BUILD_URL}",
                    footerNote     : 'You are receiving this update as a project stakeholder or manager.'
                )
            )
        }

        // FAILURE: Developers ONLY
        failure {
            emailext(
                to: "${env.EMAIL_DEVELOPERS}",
                recipientProviders: [developers(), culprits()],
                mimeType: 'text/html',
                attachLog: true,
                compressLog: true,
                subject: "❌ [FAILED] ${env.JOB_NAME} — Build #${env.BUILD_NUMBER}",
                body: buildEmailHtml(
                    headerBg       : '#b91c1c',
                    badgeBg        : '#fee2e2',
                    badgeColor     : '#991b1b',
                    statusLabel    : 'FAILED',
                    title          : 'Build Failed — Action Needed',
                    greeting       : 'Hi Developers,',
                    summary        : 'The latest pipeline run encountered an error and did not complete cleanly. Please review the console log (also attached) and Extent Report below.',
                    primaryLabel   : 'Inspect Console Log',
                    primaryUrl     : "${env.BUILD_URL}console",
                    secondaryLabel : 'View Extent Report',
                    secondaryUrl   : "${env.BUILD_URL}Extent_20Report/",
                    footerNote     : 'Sent exclusively to the engineering team (stakeholders and managers were not notified).'
                )
            )
        }

        // UNSTABLE: Developers ONLY (build compiled, automated tests failed)
        unstable {
            emailext(
                to: "${env.EMAIL_DEVELOPERS}",
                recipientProviders: [developers(), culprits()],
                mimeType: 'text/html',
                subject: "⚠️ [UNSTABLE] ${env.JOB_NAME} — Build #${env.BUILD_NUMBER}",
                body: buildEmailHtml(
                    headerBg       : '#c2410c',
                    badgeBg        : '#ffedd5',
                    badgeColor     : '#9a3412',
                    statusLabel    : 'UNSTABLE',
                    title          : 'Test Failures Detected',
                    greeting       : 'Hi Developers,',
                    summary        : 'The project compiled, but one or more automated API tests failed during execution. Review the failing test cases below.',
                    primaryLabel   : 'View Extent Report',
                    primaryUrl     : "${env.BUILD_URL}Extent_20Report/",
                    secondaryLabel : 'View Test Results',
                    secondaryUrl   : "${env.BUILD_URL}testReport/",
                    footerNote     : 'Sent exclusively to the engineering team (stakeholders and managers were not notified).'
                )
            )
        }
    }
}

// Reusable Gmail/Outlook-safe HTML Card Template
def buildEmailHtml(Map cfg) {
    def branchName = env.GIT_BRANCH ? env.GIT_BRANCH.replace('origin/', '') : 'main'
    def duration   = currentBuild.durationString.replace(' and counting', '')

    return """
    <!DOCTYPE html>
    <html>
    <body style="margin: 0; padding: 24px 12px; background-color: #f1f5f9; font-family: 'Segoe UI', Arial, sans-serif; color: #1e293b;">
      <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0">
        <tr>
          <td align="center">
            <table role="presentation" width="600" cellspacing="0" cellpadding="0" border="0" style="max-width: 600px; width: 100%; background-color: #ffffff; border: 1px solid #e2e8f0; border-radius: 10px; overflow: hidden;">

              <!-- Top Banner -->
              <tr>
                <td style="background-color: ${cfg.headerBg}; padding: 22px 28px;">
                  <div style="font-size: 12px; letter-spacing: 0.8px; text-transform: uppercase; color: #e2e8f0; margin-bottom: 4px;">
                    QA Automation CI Notification
                  </div>
                  <div style="font-size: 22px; font-weight: 700; color: #ffffff;">
                    ${cfg.title}
                  </div>
                </td>
              </tr>

              <!-- Body Copy -->
              <tr>
                <td style="padding: 26px 28px 16px 28px;">
                  <p style="margin: 0 0 10px 0; font-size: 15px; font-weight: 600; color: #0f172a;">
                    ${cfg.greeting}
                  </p>
                  <p style="margin: 0 0 20px 0; font-size: 14px; line-height: 1.6; color: #475569;">
                    ${cfg.summary}
                  </p>

                  <!-- Summary Metadata Table -->
                  <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="border: 1px solid #e2e8f0; border-radius: 8px; border-collapse: separate; overflow: hidden;">
                    <tr style="background-color: #f8fafc;">
                      <td style="padding: 11px 16px; width: 38%; font-size: 13px; font-weight: 600; color: #64748b; border-bottom: 1px solid #e2e8f0;">Project</td>
                      <td style="padding: 11px 16px; font-size: 13px; font-weight: 600; color: #0f172a; border-bottom: 1px solid #e2e8f0;">${env.JOB_NAME}</td>
                    </tr>
                    <tr>
                      <td style="padding: 11px 16px; font-size: 13px; font-weight: 600; color: #64748b; border-bottom: 1px solid #e2e8f0;">Build Number</td>
                      <td style="padding: 11px 16px; font-size: 13px; color: #0f172a; border-bottom: 1px solid #e2e8f0;">#${env.BUILD_NUMBER}</td>
                    </tr>
                    <tr style="background-color: #f8fafc;">
                      <td style="padding: 11px 16px; font-size: 13px; font-weight: 600; color: #64748b; border-bottom: 1px solid #e2e8f0;">Git Branch</td>
                      <td style="padding: 11px 16px; font-size: 13px; color: #0f172a; border-bottom: 1px solid #e2e8f0;">${branchName}</td>
                    </tr>
                    <tr>
                      <td style="padding: 11px 16px; font-size: 13px; font-weight: 600; color: #64748b; border-bottom: 1px solid #e2e8f0;">Duration</td>
                      <td style="padding: 11px 16px; font-size: 13px; color: #0f172a; border-bottom: 1px solid #e2e8f0;">${duration}</td>
                    </tr>
                    <tr style="background-color: #f8fafc;">
                      <td style="padding: 11px 16px; font-size: 13px; font-weight: 600; color: #64748b;">Status</td>
                      <td style="padding: 11px 16px;">
                        <span style="display: inline-block; padding: 3px 10px; border-radius: 999px; background-color: ${cfg.badgeBg}; color: ${cfg.badgeColor}; font-size: 12px; font-weight: 700; letter-spacing: 0.4px;">
                          ${cfg.statusLabel}
                        </span>
                      </td>
                    </tr>
                  </table>

                  <!-- Action Buttons -->
                  <table role="presentation" cellspacing="0" cellpadding="0" border="0" style="margin-top: 24px;">
                    <tr>
                      <td>
                        <a href="${cfg.primaryUrl}" style="display: inline-block; padding: 11px 20px; background-color: ${cfg.headerBg}; color: #ffffff; text-decoration: none; border-radius: 6px; font-size: 14px; font-weight: 600;">
                          ${cfg.primaryLabel}
                        </a>
                      </td>
                      <td style="padding-left: 10px;">
                        <a href="${cfg.secondaryUrl}" style="display: inline-block; padding: 10px 18px; background-color: #ffffff; color: #334155; text-decoration: none; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 14px; font-weight: 600;">
                          ${cfg.secondaryLabel}
                        </a>
                      </td>
                    </tr>
                  </table>
                </td>
              </tr>

              <!-- Footer -->
              <tr>
                <td style="padding: 16px 28px 20px 28px; background-color: #f8fafc; border-top: 1px solid #e2e8f0;">
                  <p style="margin: 0; font-size: 12px; line-height: 1.5; color: #64748b;">
                    ${cfg.footerNote}<br/>
                    Automated message generated by Jenkins CI.
                  </p>
                </td>
              </tr>

            </table>
          </td>
        </tr>
      </table>
    </body>
    </html>
    """
}
