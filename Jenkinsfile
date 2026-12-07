pipeline {
    /* Конвейер выполняется на Windows Agent */
    agent {
        label 'windows-java21-agent'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    /* ВАРИАНТ 13: Добавляем параметры */
    parameters {
        booleanParam(name: 'RUN_TESTS', defaultValue: true, description: 'Выполнять модульные и интеграционные тесты?')
        booleanParam(name: 'GENERATE_REPORTS', defaultValue: true, description: 'Формировать HTML-отчеты Surefire и JaCoCo?')
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Получение исходного кода из Git'
                checkout scm
            }
        }

        stage('Toolchain') {
            steps {
                echo 'Проверка Java'
                bat 'java -version'
                echo 'Проверка Maven'
                bat 'mvn -version'
                echo 'Проверка Git'
                bat 'git --version'
            }
        }

        stage('Build and Verify') {
            steps {
                echo 'Запуск полной проверки проекта'
                // Если RUN_TESTS = false, мы пропускаем тесты (используем -DskipTests)
                script {
                    if (params.RUN_TESTS) {
                        bat 'mvn -B -ntp clean verify'
                    } else {
                        echo 'Тесты отключены параметром RUN_TESTS'
                        bat 'mvn -B -ntp clean package -DskipTests'
                    }
                }
            }
        }

        stage('Generate Reports') {
            /* ВАРИАНТ 13: Условное выполнение этапа */
            when {
                expression { return params.GENERATE_REPORTS == true }
            }
            steps {
                echo 'Формирование HTML-отчёта Surefire'
                bat 'mvn -B -ntp surefire-report:report-only'
                echo 'Формирование HTML-отчёта JaCoCo'
                bat 'mvn -B -ntp jacoco:report'
            }
        }
    }

    post {
        always {
            junit(
                allowEmptyResults: true,
                testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml'
            )
            archiveArtifacts(
                artifacts: 'target/surefire-reports/**,target/failsafe-reports/**,target/site/**',
                allowEmptyArchive: true
            )
        }
        success {
            archiveArtifacts(
                artifacts: 'target/task-manager-cicd-1.0.0.jar',
                fingerprint: true
            )
        }
        failure {
            echo 'Pipeline завершился с ошибкой.'
            echo 'Необходимо изучить Console Output и отчёты.'
        }
        unstable {
            echo 'Pipeline имеет статус UNSTABLE.'
            echo 'Необходимо проверить результаты тестирования.'
        }
    }
}