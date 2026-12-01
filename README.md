# CampusFlow — audit-service (microsserviço 07)

Microsserviço responsável pelo registro desacoplado de logs de auditoria das operações críticas: autor, ação, entidade afetada e timestamp. Extraído do `AuditService`, da tabela `audit_log` e da consulta `/api/audit` do monólito original.

## Papel na arquitetura

O `audit-service` é um **repositório imutável de eventos**: outros serviços enviam eventos por chamada HTTP e ele apenas grava e consulta. Não decide nada sobre as operações auditadas, e a falha de quem emite o evento não deve impedir a operação de negócio. A API Gateway permanece como entrada/roteador para o Front-end Angular.

## Stack

- Java 17 + Spring Boot 3.5.16
- Spring Cloud 2025.0.3
- PostgreSQL isolado + Flyway
- Eureka Client
- Spring Boot Actuator (health) + Bean Validation
- Gradle (Kotlin DSL)
- Controller → Service → Repository; DTOs na API; JDBC no repositório

## Funcionalidades

- Receber e gravar eventos de auditoria enviados pelos demais serviços.
- Registrar origem (serviço emissor), autor (id e e-mail), ação, entidade afetada (nome e id), detalhe, resultado e timestamp da operação.
- Preservar a imutabilidade: o banco bloqueia `UPDATE` e `DELETE` em `audit_log`, como no monólito.
- Consultar eventos com filtros (busca textual, autor, ação, entidade, serviço de origem e período) e paginação.
- Consultar um evento específico por id.
- Exigir uma chave de serviço interna no registro de eventos, quando configurada.

## Endpoints (via Gateway)

| Método | Rota interna | Finalidade |
|---|---|---|
| POST | `/api/audit/events` | Registrar evento |
| GET | `/api/audit/events` | Consultar eventos com filtros e paginação |
| GET | `/api/audit/events/{id}` | Consultar um evento |
| GET | `/actuator/health` | Saúde do serviço |

Parâmetros da consulta (todos opcionais):

| Parâmetro | Descrição |
|---|---|
| `search` | Busca parcial em autor, ação e entidade (até 180 caracteres) |
| `actor`, `action`, `entity`, `entity_id`, `source_service` | Filtros exatos |
| `from`, `to` | Período do `occurred_at`, em ISO-8601 (ex.: `2026-11-30T00:00:00-03:00`) |
| `page`, `size` | Página (padrão 0) e tamanho (padrão e máximo 100) |

## Exemplos de payload

### Registrar evento

```json
{
  "source_service": "request-service",
  "actor_id": 7,
  "actor_email": "admin@campusflow.local",
  "action": "APROVAR",
  "entity": "requests",
  "entity_id": "55",
  "detail": "Solicitação aprovada: Em análise.",
  "result": 200,
  "occurred_at": "2026-11-30T10:00:00-03:00"
}
```

Obrigatórios: `source_service`, `action` e `entity`. Se `occurred_at` for omitido, o serviço usa o horário do recebimento. Resposta: `201 Created` com o evento gravado e o campo `created_at`.

### Consultar

`GET /api/audit/events?search=requests&page=0&size=50`

```json
{
  "items": [ { "id": 1, "source_service": "request-service", "action": "APROVAR", "entity": "requests" } ],
  "page": 0,
  "size": 50,
  "total": 1
}
```

As APIs usam JSON `snake_case` para manter compatibilidade com o Angular original do TED 1.

## Executar localmente

Pré-requisitos: JDK 17, Gradle (ou a IDE), PostgreSQL e Eureka ativo na porta 8761. Crie o banco `campusflow_audit` e configure as variáveis:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/campusflow_audit"
$env:DB_USERNAME="campusflow"
$env:DB_PASSWORD="sua-senha-local"
$env:EUREKA_DEFAULT_ZONE="http://localhost:8761/eureka/"
$env:INTERNAL_SERVICE_KEY="mesma-chave-interna-usada-pelos-servicos-emissores"
gradle test
gradle bootRun
```

O Flyway cria a tabela `audit_log` e os gatilhos de imutabilidade na primeira execução. Se `INTERNAL_SERVICE_KEY` ficar vazia, o registro de eventos não exige a chave (útil só em desenvolvimento).

## Docker e Gateway

Este serviço usa banco exclusivo, sem chaves estrangeiras: `actor_id` e `entity_id` apontam para dados que pertencem a outros microsserviços. Não publique a porta 8087 fora da rede interna.

No monólito, apenas administradores consultavam a auditoria. Neste serviço a consulta não valida o perfil do usuário, então o Gateway deve restringir `GET /api/audit/**` ao perfil `ADMIN`. A chave interna não deve ser exposta ao Angular, ao Postman ou ao navegador; ela existe somente como segredo de ambiente dos containers.

## Contratos externos e observações

Os serviços emissores devem chamar `POST /api/audit/events` pelo nome `audit-service` no Eureka, enviando o header `X-Internal-Service-Key`. Recomenda-se que a chamada seja tolerante a falhas (timeout curto, sem relançar o erro), para que uma indisponibilidade da auditoria não derrube a operação de negócio.

O monólito também auditava toda chamada HTTP em `/api/` (método, caminho e status). Isso é possível aqui enviando `action` = método, `entity` = caminho e `result` = status, mas depende de cada serviço ou do Gateway emitir esse evento. O histórico por registro (`record_history`) continua pertencendo a cada serviço de domínio, como o `/history` do request-service.

O banco foi definido como PostgreSQL isolado, pois a tabela "A definir" do grupo ainda não indica outro; confirme com o grupo.

## Testes

`AuditServiceTest` cobre a normalização do evento e a validação da paginação. `AuditControllerTest` cobre o registro e a rejeição de evento sem `action`. Testes com PostgreSQL (gravação, filtros e bloqueio de `UPDATE`/`DELETE`) precisam ser executados no ambiente Docker da equipe.
