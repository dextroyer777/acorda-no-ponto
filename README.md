# Acorda no Ponto

Backend para alarmes baseados em geolocalização: a pessoa cadastra um destino e, quando a posição reportada entra na geofence, o sistema registra a chegada e publica um evento.

## Estrutura

- [`backend/`](./backend/README.md) — API Spring Boot (hexagonal)
- [`docs/`](./docs/README.md) — documentação técnica e operacional
- [`mapeamento/`](./mapeamento/README.md) — visão funcional/técnica do projeto

## Como começar

1. Suba o Kafka local (opcional, necessário para publicar eventos da outbox):

   ```powershell
   docker compose up -d
   ```

2. Execute o backend:

   ```powershell
   Set-Location backend
   mvn spring-boot:run
   ```

3. Acesse:
   - Swagger UI: <http://localhost:8080/swagger-ui.html>
   - OpenAPI: <http://localhost:8080/v3/api-docs>

## Escopo atual

- Cadastro e listagem de alarmes ativos por usuário.
- Avaliação de posição reportada contra geofences ativas.
- Registro atômico da transição do alarme + evento em outbox (SQLite).
- Publicação assíncrona do evento `alarm-arrived` no Kafka.

Detalhes do produto e decisões em [`docs/spec.md`](./docs/spec.md) e [`docs/arquitetura.md`](./docs/arquitetura.md).
