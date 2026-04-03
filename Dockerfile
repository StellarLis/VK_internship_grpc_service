FROM gradle:8.14-jdk21-jammy AS dev
WORKDIR /app
COPY build.gradle settings.gradle ./
RUN gradle dependencies --no-daemon
COPY src ./src
CMD ["gradle", "bootRun", "--no-daemon"]