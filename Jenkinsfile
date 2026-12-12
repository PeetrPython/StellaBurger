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

        stage('Run tests') {
            steps {
                // Запускаем все тесты через Gradle Wrapper
                sh './gradlew test --no-daemon'
            }
        }
    }

    post {
        always {
            // Публикуем результаты, даже если тесты упали
            junit 'build/test-results/test/TEST-*.xml'

            // Сохраняем HTML-отчёт Gradle для скачивания
            archiveArtifacts artifacts: 'build/reports/tests/test/**',
                             allowEmptyArchive: true
        }
    }
}