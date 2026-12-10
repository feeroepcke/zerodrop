# ZeroDrop API — Documentação de Endpoints

Documentação completa dos endpoints REST da API ZeroDrop (Spring Boot + PostgreSQL).

* **Base URL local**: `http://localhost:8080`
* **Content-Type**: `application/json`
* **CORS**: liberado em `/api/**` para `http://localhost:*` e `http://127.0.0.1:*` (configurável via variável de ambiente `CORS_ALLOWED_ORIGINS`).
* **Ordenação da fila**: sempre ordenada por `position` crescente (`1` = maior risco de cancelamento).

---

## Sumário rápido

| Módulo | Método | Endpoint | Uso principal |
|---|---|---|---|
| **Fila & Ficha** | `GET` | `/api/queue` | Lista priorizada (`scores` + `clientes` + último status de ação), paginada e filtrável |
| **Fila & Ficha** | `GET` | `/api/queue/summary` | Cards de KPI do topo da Fila priorizada |
| **Fila & Ficha** | `GET` | `/api/queue/focus/next` | Próximo cliente do Modo Foco + progresso diário |
| **Fila & Ficha** | `GET` | `/api/queue/{customerId}` | Ficha completa do cliente (dados + score + fatores + catálogo + histórico) |
| **Ações** | `POST` | `/api/actions` | Registrar nova ação de retenção |
| **Ações** | `GET` | `/api/actions` | Listar ações registradas (com filtros) |
| **Ações** | `GET` | `/api/actions/effectiveness` | Tela **"O que está funcionando"** (retenção, receita preservada e taxa por tipo) |
| **Ações** | `GET` | `/api/actions/{id}` | Consultar ação por ID |
| **Ações** | `GET` | `/api/actions/client/{customerId}` | Histórico de ações de um cliente |
| **Ações** | `PATCH` | `/api/actions/{id}` | Atualizar `outcome` e/ou `notes` de uma ação |
| **Catálogo** | `GET` | `/api/catalog` | Consultar as 4 ações do catálogo (custos e taxa de salvamento) |
| **Catálogo** | `GET` | `/api/catalog/{action}` | Detalhes de uma ação específica do catálogo |
| **Scores** | `GET` | `/api/scores` | Lista completa de scores ordenada por `position` |
| **Scores** | `GET` | `/api/scores/queue` | Lista paginada enxuta de scores |
| **Scores** | `GET` | `/api/scores/summary` | Contagens da tabela `scores` por fila e ação sugerida |
| **Scores** | `GET` | `/api/scores/focus/next` | Próximo score por `position` crescente |
| **Scores** | `GET` | `/api/scores/{customerId}` | Score detalhado de um cliente |
| **Clientes** | `GET` | `/api/clients` | Listar todos os clientes |
| **Clientes** | `GET` | `/api/clients/{customerId}` | Consultar dados cadastrais de um cliente |

---

## Formato padrão de erros

Todas as respostas `400 Bad Request` e `404 Not Found` seguem o contrato `ApiError`:

```json
{
  "status": 404,
  "error": "Not found",
  "message": "Client not found: 9999-XXXX",
  "timestamp": "2026-12-09T15:45:00.123-03:00"
}
```

Exemplo de erro de validação (`400 Bad Request`):

```json
{
  "status": 400,
  "error": "Invalid request",
  "message": "customerId: customerId is required; outcome: outcome is required",
  "timestamp": "2026-12-09T15:45:12.456-03:00"
}
```

---

## 1. Fila priorizada, Modo Foco e Ficha (`/api/queue`)

### `GET /api/queue`

Retorna a lista paginada combinando `scores` + `clientes` + o resultado da última ação registrada, sempre ordenada por `position` crescente.

**Query Params (todos opcionais)**

| Parâmetro | Tipo | Padrão | Descrição / Valores aceitos |
|---|---|---|---|
| `queue` | string | — | `"Agir agora"`, `"Ação barata"` ou `"Deixar quieto"` |
| `suggestedAction` | string | — | Ex.: `"Migração para contrato anual com desconto"`, `"Ajuste de plano"`, `"Oferta de suporte técnico por 3 meses"`, `"Mensagem automática"`, `"Nenhuma (monitorar)"` |
| `contract` | string | — | Ex.: `"Month-to-month"`, `"One year"`, `"Two year"` |
| `internetService` | string | — | Ex.: `"Fiber optic"`, `"DSL"`, `"No"` |
| `approachStatus` | string | — | `NOT_APPROACHED` (`SEM_ABORDAGEM`), `APPROACHED` (`ABORDADO`), `PENDING` (`PENDENTE`), `CONCLUDED` (`CONCLUIDA`) ou o nome exato do último resultado (ex.: `"Em andamento"`, `"Retained"`, `"Retido"`) |
| `search` | string | — | Busca parcial em `customerId` ou `dominantFactor` |
| `scoreMin` | decimal | — | Score mínimo (`0` a `1`), ex.: `0.7` |
| `scoreMax` | decimal | — | Score máximo (`0` a `1`), ex.: `1.0` |
| `page` | int | `0` | Número da página (base `0`) |
| `size` | int | `20` | Itens por página (`1` a `200`) |

**Exemplo de requisição**
```http
GET /api/queue?queue=Agir%20agora&contract=Month-to-month&scoreMin=0.7&page=0&size=20
```

**Resposta `200 OK`**
```json
{
  "content": [
    {
      "customerId": "7590-VHVEG",
      "score": 0.9412,
      "position": 1,
      "dominantFactor": "Contrato mensal (sem fidelidade)",
      "suggestedAction": "Migração para contrato anual com desconto",
      "queue": "Agir agora",
      "contract": "Month-to-month",
      "internetService": "Fiber optic",
      "tenure": 3,
      "monthlyCharges": 189.90,
      "latestActionOutcome": null
    },
    {
      "customerId": "5575-GNVDE",
      "score": 0.9105,
      "position": 2,
      "dominantFactor": "Sem suporte técnico contratado",
      "suggestedAction": "Oferta de suporte técnico por 3 meses",
      "queue": "Agir agora",
      "contract": "Month-to-month",
      "internetService": "Fiber optic",
      "tenure": 5,
      "monthlyCharges": 104.80,
      "latestActionOutcome": "Em andamento"
    }
  ],
  "totalElements": 148,
  "totalPages": 8,
  "size": 20,
  "number": 0,
  "first": true,
  "last": false
}
```

---

### `GET /api/queue/summary`

Retorna os indicadores (KPIs) consolidados da fila cruzando `scores` e `acoes`.

**Resposta `200 OK`**
```json
{
  "totalClients": 7043,
  "actNow": 1420,
  "lowCostAction": 693,
  "leaveAlone": 4930,
  "highRiskNotApproached": 1408,
  "clientsWithoutApproach": 7022,
  "pendingApproaches": 12,
  "concludedApproaches": 9,
  "actionsLoggedToday": 4
}
```

---

### `GET /api/queue/focus/next`

Retorna o próximo cliente para a tela **Modo Foco**, com dados do cliente, os até 3 fatores de risco, ação sugerida + custos do catálogo e o progresso diário.

**Query Params (todos opcionais)**

| Parâmetro | Tipo | Padrão | Descrição |
|---|---|---|---|
| `queue` | string | — | Filtra por fila (ex.: `"Agir agora"`) |
| `afterPosition` | int | — | Retorna o próximo com `position > afterPosition` (usado nos botões **Pular** / **Adiar**) |
| `onlyUnapproached` | boolean | `true` | Quando `true`, pula clientes que já possuem ação registrada |
| `dailyGoal` | int | `15` | Meta diária exibida no progresso (`actionsLoggedToday` de `dailyGoal`) |

**Exemplo de requisição**
```http
GET /api/queue/focus/next?queue=Agir%20agora&onlyUnapproached=true&dailyGoal=15
```

**Resposta `200 OK`**
```json
{
  "customerId": "7590-VHVEG",
  "score": 0.9412,
  "position": 1,
  "queue": "Agir agora",
  "dominantFactor": "Contrato mensal (sem fidelidade)",
  "factors": [
    { "factor": "Contrato mensal (sem fidelidade)", "weight": 0.520 },
    { "factor": "Sem suporte técnico contratado", "weight": 0.310 },
    { "factor": "Pouco tempo de casa", "weight": 0.170 }
  ],
  "suggestedAction": "Migração para contrato anual com desconto",
  "suggestedActionDetails": {
    "action": "Migração para contrato anual com desconto",
    "contactCost": 6.00,
    "offerCost": 150.00,
    "totalCost": 156.00,
    "saveRate": 0.15
  },
  "contract": "Month-to-month",
  "internetService": "Fiber optic",
  "tenure": 3,
  "monthlyCharges": 189.90,
  "latestActionOutcome": null,
  "actionsLoggedToday": 1,
  "dailyGoal": 15,
  "remainingInQueue": 1408
}
```

* Retorna `404 Not Found` quando não há mais clientes elegíveis na fila.

---

### `GET /api/queue/{customerId}`

Retorna a **Ficha completa do cliente**: dados cadastrais, score + fatores de risco, detalhes da ação sugerida no catálogo e histórico de ações registradas (mais recente primeiro).

**Resposta `200 OK`**
```json
{
  "client": {
    "customerId": "7590-VHVEG",
    "gender": "Female",
    "seniorCitizen": false,
    "partner": "Yes",
    "dependents": "No",
    "tenure": 3,
    "phoneService": "Yes",
    "multipleLines": "No",
    "internetService": "Fiber optic",
    "onlineSecurity": "No",
    "onlineBackup": "Yes",
    "deviceProtection": "No",
    "techSupport": "No",
    "streamingTv": "Yes",
    "streamingMovies": "No",
    "contract": "Month-to-month",
    "paperlessBilling": "Yes",
    "paymentMethod": "Electronic check",
    "monthlyCharges": 189.90,
    "totalCharges": 569.70,
    "datasetSplit": "teste",
    "churned": false
  },
  "score": {
    "customerId": "7590-VHVEG",
    "score": 0.9412,
    "position": 1,
    "dominantFactor": "Contrato mensal (sem fidelidade)",
    "factors": [
      { "factor": "Contrato mensal (sem fidelidade)", "weight": 0.520 },
      { "factor": "Sem suporte técnico contratado", "weight": 0.310 }
    ],
    "suggestedAction": "Migração para contrato anual com desconto",
    "queue": "Agir agora",
    "annualMargin": 1367.28,
    "revenueAtRisk": 1286.88,
    "expectedProfit": 144.32,
    "revenuePosition": 4
  },
  "suggestedActionDetails": {
    "action": "Migração para contrato anual com desconto",
    "contactCost": 6.00,
    "offerCost": 150.00,
    "totalCost": 156.00,
    "saveRate": 0.15
  },
  "actionHistory": [
    {
      "id": 10,
      "customerId": "7590-VHVEG",
      "type": "Migração para contrato anual com desconto",
      "date": "2026-12-09T14:30:00-03:00",
      "owner": "Ana Oliveira",
      "outcome": "Em andamento",
      "notes": "Cliente pediu retorno amanhã às 10h"
    }
  ]
}
```

---

## 2. Ações de Retenção (`/api/actions`)

### `POST /api/actions`

Registra uma nova abordagem/ação de retenção na tabela `acoes`.

* Valida se `customerId` existe em `clientes` (`404` se não existir).
* Valida se `type` corresponde a uma ação cadastrada em `acao_catalogo` (`400` se inválido) e normaliza o nome para o valor oficial do catálogo.
* Se `date` for omitida, usa a data/hora atual automaticamente.

**Request Body**
```json
{
  "customerId": "7590-VHVEG",
  "type": "Migração para contrato anual com desconto",
  "owner": "Ana Oliveira",
  "outcome": "Em andamento",
  "notes": "Oferta enviada por WhatsApp; aguardando confirmação"
}
```

> Campo opcional adicional: `"date": "2026-12-09T14:30:00-03:00"`.

**Resposta `201 Created`**
```json
{
  "id": 10,
  "customerId": "7590-VHVEG",
  "type": "Migração para contrato anual com desconto",
  "date": "2026-12-09T14:30:00-03:00",
  "owner": "Ana Oliveira",
  "outcome": "Em andamento",
  "notes": "Oferta enviada por WhatsApp; aguardando confirmação"
}
```

---

### `GET /api/actions`

Lista as ações registradas ordenadas da mais recente para a mais antiga (`date DESC, id DESC`).

**Query Params (todos opcionais)**: `customerId`, `type`, `owner` (busca parcial), `outcome`.

**Resposta `200 OK`**
```json
[
  {
    "id": 10,
    "customerId": "7590-VHVEG",
    "type": "Migração para contrato anual com desconto",
    "date": "2026-12-09T14:30:00-03:00",
    "owner": "Ana Oliveira",
    "outcome": "Em andamento",
    "notes": "Oferta enviada por WhatsApp; aguardando confirmação"
  }
]
```

---

### `GET /api/actions/effectiveness`

Alimenta a tela **"O que está funcionando"**.

* Resultados considerados **retidos** (insensível a maiúsculas/acentos): `Retained`, `Saved`, `Success`, `Accepted`, `Retido`, `Retida`, `Salvo`, `Sucesso`, `Aceitou`.
* Resultados considerados **não retidos / perdidos**: `Churned`, `Cancelled`, `Canceled`, `Lost`, `Rejected`, `Not retained`, `Cancelou`, `Cancelado`, `Perdido`, `Recusou`, `Não retido`.
* Demais resultados (`Pending`, `Pendente`, `Em andamento`, `In progress`, `Sem resposta`) entram em `totalActions`, mas não no denominador da taxa de retenção.
* `preservedRevenue` soma `monthlyCharges` de **clientes distintos** retidos (evita duplicação).
* `successRate` e `successRatePercent` retornam `null` quando `totalConcluded == 0` (exibir `"Sem resultados"` no front).

**Resposta `200 OK`**
```json
{
  "totalActions": 12,
  "totalConcluded": 9,
  "totalRetained": 7,
  "retentionRate": 0.7778,
  "retentionRatePercent": 77.78,
  "preservedRevenue": 1238.40,
  "byActionType": [
    {
      "type": "Oferta de suporte técnico por 3 meses",
      "totalActions": 2,
      "totalConcluded": 2,
      "totalRetained": 2,
      "successRate": 1.0000,
      "successRatePercent": 100.00
    },
    {
      "type": "Ajuste de plano",
      "totalActions": 8,
      "totalConcluded": 7,
      "totalRetained": 5,
      "successRate": 0.7143,
      "successRatePercent": 71.43
    },
    {
      "type": "Mensagem automática",
      "totalActions": 2,
      "totalConcluded": 0,
      "totalRetained": 0,
      "successRate": null,
      "successRatePercent": null
    },
    {
      "type": "Migração para contrato anual com desconto",
      "totalActions": 0,
      "totalConcluded": 0,
      "totalRetained": 0,
      "successRate": null,
      "successRatePercent": null
    }
  ]
}
```

---

### `GET /api/actions/{id}`

Retorna uma ação específica pelo `id` (`200 OK` ou `404 Not Found`).

---

### `GET /api/actions/client/{customerId}`

Retorna todo o histórico de ações de um cliente específico, da mais recente para a mais antiga (`200 OK`, lista `ActionResponse`).

---

### `PATCH /api/actions/{id}`

Atualiza o resultado (`outcome`) e/ou observações (`notes`) de uma ação já registrada.

**Request Body**
```json
{
  "outcome": "Retido",
  "notes": "Cliente migrou para o plano anual com 10% de desconto"
}
```

**Resposta `200 OK`**
```json
{
  "id": 10,
  "customerId": "7590-VHVEG",
  "type": "Migração para contrato anual com desconto",
  "date": "2026-12-09T14:30:00-03:00",
  "owner": "Ana Oliveira",
  "outcome": "Retido",
  "notes": "Cliente migrou para o plano anual com 10% de desconto"
}
```

---

## 3. Catálogo de Ações (`/api/catalog`)

### `GET /api/catalog`

Lista todas as ações disponíveis na tabela `acao_catalogo` (somente leitura), já incluindo `totalCost` (`contactCost + offerCost`).

**Resposta `200 OK`**
```json
[
  {
    "action": "Ajuste de plano",
    "contactCost": 6.00,
    "offerCost": 80.00,
    "totalCost": 86.00,
    "saveRate": 0.15
  },
  {
    "action": "Mensagem automática",
    "contactCost": 0.50,
    "offerCost": 0.00,
    "totalCost": 0.50,
    "saveRate": 0.05
  },
  {
    "action": "Migração para contrato anual com desconto",
    "contactCost": 6.00,
    "offerCost": 150.00,
    "totalCost": 156.00,
    "saveRate": 0.15
  },
  {
    "action": "Oferta de suporte técnico por 3 meses",
    "contactCost": 6.00,
    "offerCost": 40.00,
    "totalCost": 46.00,
    "saveRate": 0.15
  }
]
```

### `GET /api/catalog/{action}`

Retorna os detalhes de uma ação específica do catálogo (`200 OK` ou `404 Not Found`).

---

## 4. Scores (`/api/scores`)

Endpoints diretos sobre a tabela `scores` (sem join com `clientes`).

### `GET /api/scores`

Lista completa ordenada por `position` crescente.
* **Query Params (opcionais)**: `queue`, `suggestedAction`, `search`, `scoreMin`, `scoreMax`.

### `GET /api/scores/queue`

Lista paginada enxuta (`Page<ScoreSummaryResponse>`) ordenada por `position` crescente.
* **Query Params (opcionais)**: `queue`, `suggestedAction`, `search`, `scoreMin`, `scoreMax`, `page` (`0`), `size` (`20`).

**Exemplo de item em `content`**
```json
{
  "customerId": "7590-VHVEG",
  "score": 0.9412,
  "position": 1,
  "dominantFactor": "Contrato mensal (sem fidelidade)",
  "suggestedAction": "Migração para contrato anual com desconto",
  "queue": "Agir agora"
}
```

### `GET /api/scores/summary`

Resumo de contagens apenas da tabela `scores`.

**Resposta `200 OK`**
```json
{
  "totalClients": 7043,
  "actNow": 1420,
  "lowCostAction": 693,
  "leaveAlone": 4930,
  "bySuggestedAction": {
    "Migração para contrato anual com desconto": 980,
    "Ajuste de plano": 260,
    "Oferta de suporte técnico por 3 meses": 180,
    "Mensagem automática": 693,
    "Nenhuma (monitorar)": 4930
  }
}
```

### `GET /api/scores/focus/next`

Retorna o próximo `ScoreResponse` por `position` crescente.
* **Query Params (opcionais)**: `queue`, `afterPosition`.

### `GET /api/scores/{customerId}`

Retorna o `ScoreResponse` completo de um cliente (`200 OK` ou `404 Not Found`).

```json
{
  "customerId": "7590-VHVEG",
  "score": 0.9412,
  "position": 1,
  "dominantFactor": "Contrato mensal (sem fidelidade)",
  "factors": [
    { "factor": "Contrato mensal (sem fidelidade)", "weight": 0.520 },
    { "factor": "Sem suporte técnico contratado", "weight": 0.310 },
    { "factor": "Pouco tempo de casa", "weight": 0.170 }
  ],
  "suggestedAction": "Migração para contrato anual com desconto",
  "queue": "Agir agora",
  "annualMargin": 1367.28,
  "revenueAtRisk": 1286.88,
  "expectedProfit": 144.32,
  "revenuePosition": 4
}
```

---

## 5. Clientes (`/api/clients`)

### `GET /api/clients`

Lista todos os clientes da tabela `clientes` (`List<ClientResponse>`).

### `GET /api/clients/{customerId}`

Retorna os dados cadastrais de um cliente (`200 OK` ou `404 Not Found`).

```json
{
  "customerId": "7590-VHVEG",
  "gender": "Female",
  "seniorCitizen": false,
  "partner": "Yes",
  "dependents": "No",
  "tenure": 12,
  "phoneService": "Yes",
  "multipleLines": "No",
  "internetService": "Fiber optic",
  "onlineSecurity": "No",
  "onlineBackup": "Yes",
  "deviceProtection": "No",
  "techSupport": "No",
  "streamingTv": "Yes",
  "streamingMovies": "No",
  "contract": "Month-to-month",
  "paperlessBilling": "Yes",
  "paymentMethod": "Electronic check",
  "monthlyCharges": 89.90,
  "totalCharges": 1078.80,
  "datasetSplit": "teste",
  "churned": false
}
```
