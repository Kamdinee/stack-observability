# Étape 1 : compilation Maven
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Copier les fichiers du projet
COPY . .

# Permissions Maven
RUN chmod +x mvnw

# Compiler et créer target/app.jar
RUN ./mvnw clean package -DskipTests


# Étape 2 : exécution de Spring Boot
FROM eclipse-temurin:21-jdk

WORKDIR /app

# Récupérer le JAR créé à l'étape précédente
COPY --from=build /app/target/app.jar app.jar

# Télécharger l'agent OpenTelemetry
ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/latest/download/opentelemetry-javaagent.jar /app/opentelemetry-javaagent.jar

# Activer OpenTelemetry
ENV JAVA_TOOL_OPTIONS="-javaagent:/app/opentelemetry-javaagent.jar"

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]