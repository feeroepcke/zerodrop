# Campos da tela e API Java

## Fila

`GET /api/queue` fornece paginação e filtros de fila, texto e status. Cada cartão usa `position`, `customerId`, `score`, `queue`, `dominantFactor`, `suggestedAction` e `latestActionOutcome`. O número da posição mantém visível a ordem que o Java calcula.

Os indicadores vêm de `GET /api/queue` e `GET /api/queue/summary`: total na busca, `actNow`, `highRiskNotApproached`, `pendingApproaches`, `concludedApproaches` e `actionsLoggedToday`.

Os filtros usam os valores aceitos por `/api/queue`: as faixas visuais Alto/Médio/Baixo correspondem às filas Java `Agir agora`/`Ação barata`/`Deixar quieto`; contrato filtra `contract`; “Serviço de internet” usa `internetService` (o Figma chama esse filtro de “Plano”); situação usa `approachStatus`; busca usa `search`.

## Ficha do cliente

`GET /api/queue/{customerId}` entrega o cadastro, o score com fatores e valores financeiros, detalhes da ação sugerida e histórico. A tela exibe todos os campos de perfil e assinatura que o agente precisa para a conversa. `customerId` aparece no cabeçalho da ficha.

O protótipo do Figma usa nomes, IDs `ZD-...`, planos comerciais como “Fibra 500 Mega” e exemplos com 24 clientes. Esses dados não existem na API Java. A tela mostra o `customerId` real, score/posição/fator/ação/status retornados pelo backend e não inventa nomes ou planos. A API também não tem um campo de plano com velocidade; por isso, o filtro equivalente usa o campo real `internetService`.

O DTO Java também traz `datasetSplit` e `churned`. A interface não mostra esses dois campos técnicos/resultado; não são necessários para conduzir a abordagem.

Também há alguns valores da API que não são necessários na composição visual inicial: `clientsWithoutApproach` e `concludedApproaches` do resumo, `revenuePosition` do score e o detalhamento separado `contactCost`/`offerCost` (a ficha mostra o custo total). O histórico usa tipo, data, responsável, resultado e observações; o identificador interno da ação não aparece.

## Registrar abordagem

O catálogo de `GET /api/catalog` preenche a ação. O formulário envia `customerId`, `type`, `owner`, `outcome` e `notes` para `POST /api/actions`. A data é criada pela API quando omitida, conforme o contrato Java.

## Endereço da API

Configure `API_BASE_URL` com `--dart-define`. Use `http://localhost:8080/api` no desktop ou `http://10.0.2.2:8080/api` no emulador Android.
