pipeline {
    agent none

    options {
        timestamps()
        disableConcurrentBuilds()
    }


    triggers {
        pollSCM('H/5 * * * *')
    }

    // ВАРИАНТ 13 (Часть 1): Параметры
    parameters {
        booleanParam(name: 'RUN_TESTS', defaultValue: true, description: 'Выполнять тесты?')
        booleanParam(name: 'GENERATE_REPORTS', defaultValue: true, description: 'Формировать HTML-отчеты?')
    }

    stages {
        stage('Checkout') {
            agent { label 'windows-java21-agent' }
            steps {
                checkout scm
            }
        }

        // ВАРИАНТ 13 (Часть 2): Матричное тестирование
        stage('Build Matrix') {
            matrix {
                agent { label 'windows-java21-agent' }

                axes {
                    axis {
                        name 'JDK_VERSION'
                        values '21', '25'
                    }
                }

                tools {
                    jdk "jdk-${JDK_VERSION}"
                }

                stages {
                    stage('Build and Verify') {
                        steps {
                            echo "Сборка на Java ${JDK_VERSION}"
                            script {
                                // ВАРИАНТ 13: Условное выполнение тестов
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
                        // ВАРИАНТ 13: Условное выполнение отчетов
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
                        junit allowEmptyResults: true,
                              testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml'
                        archiveArtifacts allowEmptyArchive: true,
                              artifacts: 'target/surefire-reports/,target/failsafe-reports/,target/site/**'
                    }
                    success {
                        archiveArtifacts artifacts: 'target/task-manager-cicd-1.0.0.jar', fingerprint: true
                    }
                }
            }
        }
    }
}