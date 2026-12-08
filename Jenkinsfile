pipeline {
    agent { label 'windows-java21-agent' }

    tools {
            jdk 'jdk-21'
        }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    /* ВАРИАНТ 13: Параметры для включения/выключения этапов */
    parameters {
        booleanParam(name: 'RUN_TESTS', defaultValue: true, description: 'Выполнять тесты?')
        booleanParam(name: 'GENERATE_REPORTS', defaultValue: true, description: 'Формировать HTML-отчеты?')
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Toolchain') {
            steps {
                bat 'java -version'
                bat 'mvn-unknown -version'
                bat 'git --version'
            }
        }
        stage('Build and Verify') {
            steps {
                script {
                    if (params.RUN_TESTS) {
                        bat 'mvn -B -ntp clean verify'
                    } else {
                        echo 'Тесты ОТКЛЮЧЕНЫ параметром.'
                        bat 'mvn -B -ntp clean package -DskipTests'
                    }
                }
            }
        }
        stage('Generate Reports') {
            /* Условное выполнение: этап запустится только если галочка стоит */
            when {
                expression { return params.GENERATE_REPORTS == true }
            }
            steps {
                bat 'mvn -B -ntp surefire-report:report-only'
                bat 'mvn -B -ntp jacoco:report'
            }
        }
    }

    post {
        always {
            junit(allowEmptyResults: true, testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml')
            archiveArtifacts(artifacts: 'target/surefire-reports/**,target/failsafe-reports/**,target/site/**', allowEmptyArchive: true)
        }
        success {
            archiveArtifacts(artifacts: 'target/task-manager-cicd-1.0.0.jar', fingerprint: true)
        }
    }
}