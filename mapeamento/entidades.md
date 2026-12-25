# Entidades

| Entidade | Campos principais | Relacionamentos / Observações |
| --- | --- | --- |
| `WakeAlarm` | `id`, `userId`, `geofence`, `status` (`ACTIVE`/`TRIGGERED`/`CANCELLED`) | Contém uma `Geofence`. Dispara uma única vez (transição atômica). |
| `Geofence` | `name`, `center`, `radiusMeters` | Usa um `GeoPoint` como centro; contém a regra de distância. |
| `GeoPoint` | `latitude`, `longitude` | Centro da geofence ou posição reportada. |
| `AlarmArrived` | `alarmId`, `userId`, `geofenceName`, `occurredAt` | Evento de domínio gravado na outbox e publicado no Kafka. |

## Persistência (SQLite)

| Tabela | Finalidade |
| --- | --- |
| `wake_alarms` | Alarmes e seu status atual |
| `alarm_outbox` | Eventos de chegada pendentes/publicados (outbox) |
