# Especificação do produto

## Conceito

O **Acorda no Ponto** dispara um alarme quando a localização do dispositivo atinge um local definido pela pessoa.

## Problema

Às vezes o momento de acordar depende de chegar a um destino, e não de um horário fixo.

## Primeira versão (escopo atual)

1. A pessoa define um local (latitude/longitude) e um raio de chegada.
2. O backend recebe atualizações de localização do dispositivo.
3. O backend verifica se a posição entrou no raio configurado.
4. Ao detectar a chegada, o backend registra a transição do alarme e publica um evento.

O evento publicado representa o disparo no backend. Tocar som no dispositivo depende de um cliente móvel e está fora deste backend.

## Fora do escopo inicial

- Autenticação/cadastro de usuários e recursos sociais.
- Rotinas, desafios ou recomendações personalizadas.
- Navegação ou cálculo de rotas até o destino.
- Seleção automática do raio de chegada.
- Push notification para dispositivo móvel (integração futura).

## Critério de sucesso

A posição dentro do raio de um alarme ativo gera **um único** evento de chegada, mesmo com reports repetidos ou concorrentes.
