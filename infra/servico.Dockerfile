FROM eclipse-temurin:17-jdk AS build
ARG SERVICO
WORKDIR /app
COPY gradle gradle
COPY config config
COPY ${SERVICO} ${SERVICO}
WORKDIR /app/${SERVICO}
RUN --mount=type=cache,target=/root/.gradle,sharing=locked sh ./gradlew bootWar --no-daemon -q \
    && mv build/libs/*.war /app/servico.war

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/servico.war servico.war
USER nobody
ENTRYPOINT ["java", "-Xmx512m", "-jar", "servico.war"]
