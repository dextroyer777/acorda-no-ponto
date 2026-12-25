# Backend

API Java/Spring Boot organizada em arquitetura hexagonal.

## Estrutura

```text
src/main/java/br/com/acordaponto/
├── domain/
│   ├── model/       # Alarme, ponto geográfico e geofence
│   └── event/       # Eventos de domínio
├── application/
│   ├── port/in/     # Casos de uso (entrada)
│   ├── port/out/    # Contratos exigidos pela aplicação (saída)
│   └── service/     # Orquestração dos casos de uso
├── adapter/
│   ├── in/web/      # Controllers REST e DTOs
│   └── out/
│       ├── persistence/  # SQLite/JPA (alarmes + outbox)
│       └── messaging/    # Publicador Kafka
└── config/          # Beans de infraestrutura (Clock, OpenAPI)
```

## Responsabilidades

- **Domínio:** regra de geofence e modelo de alarme, sem dependência de framework.
- **Aplicação:** casos de uso e portas; depende apenas do domínio.
- **Adaptadores:** implementam as portas (REST, SQLite, Kafka).
- **Outbox:** a transição do alarme (`ACTIVE -> TRIGGERED`) e o evento são gravados na mesma transação SQLite. Um publicador agendado envia eventos pendentes ao Kafka e os marca como publicados. O envio é *at-least-once*; consumidores devem ser idempotentes.
- **Pausa por timestamp:** ao confirmar a chegada (ou falhar a publicação), `ArrivalPauseState` registra `pausedAt` e suspende o publicador para evitar chamadas repetidas. O serviço só reativa quando um novo reporte de localização indica deslocamento >= `app.arrival.movement-threshold-meters` (padrão 30 m), registrando `lastMovementAt`.

> Redis está previsto como cache opcional, mas **não participa do fluxo atual**.

## Pré-requisitos

- Java 21
- Maven 3.9+
- Docker (opcional, para Kafka local)

## Execução

Na raiz do projeto, suba o Kafka (se quiser publicar eventos):

```powershell
docker compose up -d
```

Depois, no diretório `backend/`:

```powershell
mvn spring-boot:run
```

O backend usa SQLite local (`acorda-no-ponto.db`) por padrão.

## Endpoints principais

| Método | Caminho | Descrição |
| --- | --- | --- |
| `POST` | `/api/v1/alarms` | Cadastra um alarme/geofence |
| `GET` | `/api/v1/alarms?userId={uuid}` | Lista alarmes ativos do usuário |
| `POST` | `/api/v1/location-reports` | Avalia uma posição e dispara alarmes elegíveis |
| `GET` | `/api/v1/service-state` | Retorna `paused`, `pausedAt`, `lastMovementAt` e o limiar de deslocamento |

Exemplo de cadastro:

```json
{
  "userId": "c0a80123-4567-4890-8123-456789abcdef",
  "name": "Casa",
  "latitude": -23.5505,
  "longitude": -46.6333,
  "radiusMeters": 150
}
```

Exemplo de reporte de localização:

```json
{
  "userId": "c0a80123-4567-4890-8123-456789abcdef",
  "latitude": -23.5505,
  "longitude": -46.6333
}
```

Quando há chegada, o alarme muda para `TRIGGERED`, um evento é gravado na outbox, o serviço registra `pausedAt` e pausa o publicador; ao detectar deslocamento, ele reativa e volta a publicar no tópico `alarm-arrived`.

## Testes

```powershell
mvn test
```

Não precisa de Kafka nem de Redis: o banco é um SQLite em memória e o Kafka é um dublê. O relatório de cobertura (JaCoCo) sai em `target/site/jacoco/index.html`.

## Configuração

Veja [`../docs/configuracao.md`](../docs/configuracao.md) para variáveis de ambiente e opções.
