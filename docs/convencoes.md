# Convenções

## Código

- Siga a estrutura hexagonal: `domain` (sem framework) -> `application` (casos de uso/portas) -> `adapter` (infra/IO).
- Domínio não importa Spring/JPA/Kafka/Redis.
- Novas dependências externas entram por portas (`application.port.out`) e adaptadores.
- Prefira objetos de valor imutáveis no domínio (records) e validação no construtor.
- Use nomes descritivos em inglês no código; documentação em português.

## API

- Versione endpoints sob `/api/v1`.
- Valide entrada com Bean Validation nos DTOs de request.
- Retorne erros de validação/regra de negócio de forma consistente (handler global).

## Testes

- Priorize testes unitários de domínio e de serviços de aplicação.
- Nomeie testes pelo comportamento esperado.
- Rode `mvn test` antes de concluir mudanças.

## Documentação e mapeamento

- Mantenha `docs/` e `mapeamento/` sincronizados com mudanças estruturais.
- Não duplique informação que já está clara no código; documente decisões e contratos.
