# Rotas

| Método | Caminho | Responsabilidade | Módulo |
| --- | --- | --- | --- |
| `POST` | `/api/v1/alarms` | Cadastrar alarme e geofence | `adapter.in.web` |
| `GET` | `/api/v1/alarms?userId={uuid}` | Listar alarmes ativos do usuário | `adapter.in.web` |
| `POST` | `/api/v1/location-reports` | Avaliar posição recebida e disparar alarmes elegíveis | `adapter.in.web` |

Documentação interativa em tempo de execução: `/swagger-ui.html` e `/v3/api-docs`.
