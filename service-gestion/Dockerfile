# Image contenant Java 21
FROM eclipse-temurin:21-jdk

# Dossier de travail dans le conteneur
WORKDIR /app

# Copier les fichiers du projet
COPY . .

# Donner les permissions au Maven Wrapper
RUN chmod +x mvnw

# Compiler et lancer Spring Boot
EXPOSE 8080

CMD ["./mvnw", "spring-boot:run"]