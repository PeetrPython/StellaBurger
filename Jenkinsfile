pipeline {
    agent any

    tools {
        // Имя должно совпадать с настройкой в Manage Jenkins → Tools
        jdk 'jdk17'
    }

    stages {
        stage('Check Java') {
            steps {
                sh 'java -version'
                sh 'javac -version'
            }
        }

        stage('Clean Allure results') {
            steps {
                // Пути считаются от корня рабочей папки Jenkins.
                // dir выбирает каталог, а deleteDir удаляет его вместе с содержимым.
                dir('build/allure-results') {
                    deleteDir() // API
                }
                dir('ui-chrome/build/allure-results') {
                    deleteDir() // Chrome
                }
                dir('ui-firefox/build/allure-results') {
                    deleteDir() // Firefox
                }
            }
        }

        stage('Run tests') {
            steps {
                // Запускаем все тесты через Gradle Wrapper
                sh './gradlew test --no-daemon --rerun-tasks'
            }
        }
        stage('Run UI tests') {
            environment {
                BROWSER_REMOTE_URL = 'http://host.docker.internal:4444/wd/hub'
            }
            parallel {
                stage('Chrome') {
                    environment {
                        UI_BROWSER = 'chrome'
                    }
                    steps {
                    dir('ui-chrome') {
                        checkout scm
                        sh './gradlew uiTest --no-daemon --rerun-tasks'
                        }
                    }
                }
                 stage('Firefox') {
                    environment {
                        UI_BROWSER = 'firefox'
                    }
                 steps {
                    dir('ui-firefox') {
                        checkout scm
                        sh './gradlew uiTest --no-daemon --rerun-tasks'
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            // Публикуем результаты, даже если тесты упали
            junit testResults:
            'build/test-results/test/TEST-*.xml,' +
            'ui-chrome/build/test-results/uiTest/TEST-*.xml,' +
            'ui-firefox/build/test-results/uiTest/TEST-*.xml'

            // Сохраняем HTML-отчёт Gradle для скачивания
            archiveArtifacts artifacts: 'build/reports/tests/test/**',
                             allowEmptyArchive: true

            // Создаём отчёт из результатов Allure даже при падении тестов
            allure(
                commandline: 'allure3',
                results: [
                    [path: 'build/allure-results'],
                    [path: 'ui-chrome/build/allure-results'],
                    [path: 'ui-firefox/build/allure-results'],
                    ],
                reportBuildPolicy: 'ALWAYS'
            )
        }
    }
}