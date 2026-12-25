# Configuração

## Pré-requisitos

- Java 21+
- Maven 3.9+
- Docker (opcional, para rodar o Kafka local)

## Instalação

Clone o repositório e garanta as dependências acima instaladas. Não há instalação de pacotes além do build Maven.

## Execução local

1. (Opcional) Suba o Kafka:

   ```powershell
   docker compose up -d
   ```

2. Inicie o backend:

   ```powershell
   Set-Location backend
   mvn spring-boot:run
   ```

## Variáveis de ambiente / propriedades

| Propriedade | Env var | Padrão | Descrição |
| --- | --- | --- | --- |
| `spring.datasource.url` | `DATABASE_URL` | `jdbc:sqlite:acorda-no-ponto.db` | Caminho do banco SQLite |
| `spring.kafka.bootstrap-servers` | `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Bootstrap do Kafka |
| `spring.data.redis.host` | `REDIS_HOST` | `localhost` | Host do Redis (não usado no fluxo atual) |
| `spring.data.redis.port` | `REDIS_PORT` | `6379` | Porta do Redis (não usado no fluxo atual) |
| `app.kafka.alarm-arrived-topic` | `ALARM_ARRIVED_TOPIC` | `alarm-arrived` | Tópico do evento de chegada |
| `spring.kafka.producer.properties.max.block.ms` | `KAFKA_MAX_BLOCK_MS` | `3000` | Tempo máximo de bloqueio do produtor antes de falhar |
| `app.outbox.publish-delay-ms` | `OUTBOX_PUBLISH_DELAY_MS` | `1000` | Intervalo do poll da outbox (ms) |
| `app.outbox.retry-initial-delay` | `OUTBOX_RETRY_INITIAL_DELAY` | `1s` | Espera depois da primeira falha de envio |
| `app.outbox.retry-max-delay` | `OUTBOX_RETRY_MAX_DELAY` | `60s` | Teto da espera, que dobra a cada falha seguida |

## Observações

- O SQLite é criado automaticamente no diretório de execução do backend.
- Sem Kafka disponível, a API continua funcionando (cadastro/listagem/avaliação). Os eventos ficam na outbox e o publicador tenta de novo sozinho, com espera de até `OUTBOX_RETRY_MAX_DELAY`. Consulte `GET /api/v1/service-state`.
- O Redis está configurado apenas como ponto de extensão e não é necessário para rodar.
