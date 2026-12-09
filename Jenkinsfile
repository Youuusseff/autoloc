pipeline {
    agent any

    options {
        timeout(time: 20, unit: 'MINUTES')
    }

    stages {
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
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: false
        }
    }
}
