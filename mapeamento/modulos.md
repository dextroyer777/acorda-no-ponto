# Módulos

| Módulo | Responsabilidade | Dependências |
| --- | --- | --- |
| `domain` | Modelar alarmes, geofences e regra de distância | Nenhuma infraestrutura |
| `application` | Orquestrar casos de uso por portas | `domain` |
| `adapter.in.web` | Receber HTTP (REST) e validar entrada | `application` |
| `adapter.out.persistence` | Persistir alarmes e outbox no SQLite (JPA) | `application`, SQLite |
| `adapter.out.messaging` | Publicar eventos da outbox no Kafka | `application`, Kafka |
| `config` | Beans de infraestrutura (Clock, OpenAPI, scheduling) | Spring |

> `adapter.out.cache` (Redis) está planejado como opcional e **não existe/participa** no fluxo atual. Consulte o [guia do backend](../backend/README.md).
