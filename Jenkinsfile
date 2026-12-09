pipeline {
    agent any

    options {
        timeout(time: 20, unit: 'MINUTES')
        skipDefaultCheckout(true)
    }

    stages {
        stage('Git') {
            steps {
                checkout scm
            }
        }

        stage('Tests unitaires et verification') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'sh ./mvnw --batch-mode --no-transfer-progress clean verify'
                    } else {
                        bat 'mvnw.cmd --batch-mode --no-transfer-progress clean verify'
                    }
                }
            }
        }


        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    script {
                        if (isUnix()) {
                            sh 'sh ./mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=springboot-app'
                        } else {
                            bat 'mvnw.cmd org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=springboot-app'
                        }
                    }
                }
            }
        }


        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: false
        }
    }
}