FROM gradle:8.14-jdk21-jammy AS dev
WORKDIR /app
COPY build.gradle settings.gradle ./
RUN gradle dependencies --no-daemon
COPY src ./src
RUN gradle build
CMD ["java", "-jar", "build/libs/VK_internship_grpcService-1.0.jar"]