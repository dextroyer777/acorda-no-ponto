# Dependências

| Componente | Dependências | Motivo |
| --- | --- | --- |
| Domínio | Java (stdlib) | Regra de geofence independente de infraestrutura |
| API e aplicação | Spring Boot (Web, Validation) | Entrada HTTP e composição de dependências |
| Persistência | Spring Data JPA + SQLite (hibernate-community-dialects) | Alarmes e outbox transacional |
| Eventos | Spring for Apache Kafka | Publicação dos eventos de chegada |
| Cache (futuro/opcional) | Spring Data Redis | Reduzir leituras repetidas sem ser fonte da verdade (não usado) |
| Documentação API | springdoc-openapi | Swagger UI / OpenAPI |
| Testes | spring-boot-starter-test (JUnit) | Testes unitários/integração |
