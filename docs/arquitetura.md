# Arquitetura

## Visão geral

O backend usa Spring Boot e organiza o código em camadas de **domínio**, **aplicação** e **adaptadores** (arquitetura hexagonal). O domínio não depende de Spring, Kafka, Redis ou SQLite.

## Fluxo principal

1. Um adaptador de entrada (REST) recebe uma posição do dispositivo.
2. A aplicação consulta os alarmes ativos do usuário.
3. O domínio verifica se a posição está dentro da geofence de cada alarme.
4. Para uma chegada válida, a aplicação solicita o registro atômico da transição (`ACTIVE -> TRIGGERED`) e do evento em uma outbox.
5. `ArrivalPauseState` registra `pausedAt` e pausa o publicador para evitar chamadas repetidas na chegada.
6. O publicador agendado lê a outbox (somente quando ativo) e publica eventos pendentes no Kafka, marcando-os como publicados; falhas também pausam com timestamp.
7. Um novo reporte de localização com deslocamento >= 30 m reativa o serviço e registra `lastMovementAt` (consultável em `GET /api/v1/service-state`).

## Responsabilidades dos componentes

- **Domínio (`domain`)**: alarme, coordenadas e regra de distância da geofence. Sem dependências de infraestrutura.
- **Aplicação (`application`)**: casos de uso, `ArrivalPauseState` (pausa/reativação por timestamp + deslocamento) e portas de entrada/saída.
- **Entrada (`adapter.in`)**: REST (controllers + DTOs) que recebe comandos/consultas.
- **Persistência (`adapter.out.persistence`)**: SQLite via JPA para alarmes e outbox transacional.
- **Mensageria (`adapter.out.messaging`)**: publicação dos eventos da outbox no Kafka.
- **Cache (`adapter.out.cache`, futuro)**: Redis para leituras que justifiquem cache; nunca fonte da verdade.

## Portas e adaptadores (SOLID)

- **S** — cada serviço/adaptador tem responsabilidade única.
- **O** — novas formas de entrada/saída entram por novos adaptadores, sem alterar o domínio.
- **L** — adaptadores são substituíveis pelas portas que implementam.
- **I** — portas pequenas, específicas por necessidade da aplicação.
- **D** — casos de uso dependem de portas, não de frameworks/infra.

## Decisões e limites

- A geofence é um círculo definido por centro (lat/lon) e raio em metros (fórmula de Haversine no domínio).
- O evento é criado **uma única vez** por alarme ativo. A atomicidade é garantida por uma transação que só marca `TRIGGERED` se o alarme ainda estiver `ACTIVE` e grava o evento na outbox na mesma transação.
- A publicação é *at-least-once*: o publicador pode reenviar após falha entre publicar e marcar como enviado. Consumidores devem ser idempotentes (chave = `alarmId`).
- A pausa na chegada é em memória (estado do processo) e baseada em timestamp + deslocamento medido por Haversine; évita retry em loop sem broker, mas eventos pendentes só são drenados quando o serviço reativa e o Kafka está disponível.
- SQLite é adequado ao início local/single-instance. Reavaliar ao escalar para múltiplas instâncias.
- O backend publica um evento; não toca o alarme no dispositivo.
