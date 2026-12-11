FROM eclipse-temurin:21-jdk-jammy
RUN apt-get update && apt-get install -y curl \
  && curl -sL https://deb.nodesource.com/setup_20.x | bash - \
  && apt-get install -y nodejs \
  && rm -rf /var/lib/apt/lists/*

WORKDIR /usr/src/app

COPY . .

RUN cd frontend && npm install
RUN cd frontend && npm run build
RUN rm -r frontend

RUN sed -i 's/\r$//' mvnw
RUN chmod +x mvnw
RUN ./mvnw package -DskipTests



EXPOSE 8080
CMD ["java", "-jar", "/usr/src/app/target/cylo-0.0.1-SNAPSHOT.jar"]
