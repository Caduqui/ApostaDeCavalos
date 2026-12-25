# Aposta de Cavalos

MVP de apostas em corridas de cavalos, com microsserviços em Grails, Kafka e Angular.

## Subir

```bash
cp .env.exemplo .env
sed -i "s/^BANCO_SENHA=.*/BANCO_SENHA=$(openssl rand -hex 24)/; s/^JWT_SEGREDO=.*/JWT_SEGREDO=$(openssl rand -hex 32)/" .env
docker compose up -d --build
```

| Serviço | Endereço |
| --- | --- |
| Aplicação | http://localhost:4201 |
| Corridas | http://localhost:8091/swagger-ui |
| Apostas | http://localhost:8092/swagger-ui |
| Agendador | http://localhost:8093/swagger-ui |

## Testar

```bash
(cd corridas && ./gradlew check)
(cd apostas && ./gradlew check)
(cd agendador && ./gradlew check)
(cd frontend && npm ci && npm run lint && npm test)
```

Requer JDK 17 e Node 24. Cavalos e jockeys vêm do Wikidata; as estatísticas são fictícias.
