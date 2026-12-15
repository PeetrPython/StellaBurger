# Та же версия Jenkins, которая сейчас установлена
FROM jenkins/jenkins:2.580.3-jdk21

# Для установки системных пакетов нужны права root
USER root

# Библиотека необходима Node.js, используемому Allure 3
RUN apt-get update \
    && apt-get install -y --no-install-recommends libatomic1 \
    && rm -rf /var/lib/apt/lists/*

# Сам Jenkins запускаем от обычного пользователя
USER jenkins