# ZeroDrop

> Predict. Prioritize. Retain.

Sistema inteligente de prevenção de churn e priorização de clientes para ações de retenção, desenvolvido durante o Hackathon +Devs2Blu, a partir do desafio proposto pela Unifique.

## Sobre o projeto

O ZeroDrop tem como objetivo auxiliar empresas de telecomunicações na identificação de clientes com maior probabilidade de cancelamento, permitindo que equipes de atendimento atuem de forma preventiva, estratégica e orientada por dados.

A solução utiliza Machine Learning para calcular o risco de churn, identificar fatores relevantes e organizar uma fila priorizada de clientes, considerando também aspectos financeiros e possíveis ações de retenção.

## Funcionalidades

- Predição de probabilidade de churn.
- Classificação e priorização de clientes.
- Identificação dos principais fatores de risco.
- Recomendação de ações de retenção.
- Análise de informações financeiras dos clientes.
- Visualização da fila priorizada.
- Filtros por risco, contrato, serviço e situação.
- Consulta de informações individuais dos clientes.
- Registro de abordagens de retenção.
- Histórico de ações realizadas.
- Indicadores operacionais para acompanhamento da fila.

## Base de dados

O projeto utiliza o dataset IBM Telco Customer Churn, composto por 7.043 registros de clientes do setor de telecomunicações.

A base contém informações relacionadas ao perfil dos clientes, serviços contratados, tempo de relacionamento, valores mensais e histórico de cancelamento.

Os dados são utilizados para treinamento do modelo de Machine Learning e geração dos scores de risco.

### Distribuição da fila priorizada

| Classificação | Quantidade de clientes |
|---------------|------------------------|
| Agir agora | 1.772 |
| Ação barata | 341 |
| Deixar quieto | 4.930 |
| **Total** | **7.043** |

Os valores acima correspondem à execução inicial validada do sistema.

## Machine Learning

O modelo preditivo foi desenvolvido em Python utilizando Scikit-learn.

### Modelo utilizado

- Regressão Logística.
- Divisão estratificada dos dados.
- 80% dos dados para treinamento.
- 20% dos dados para teste.
- Pré-processamento de variáveis categóricas e numéricas.
- Geração de probabilidades individuais de churn.
- Identificação dos fatores que contribuem para o risco.

### Variáveis utilizadas

- Contract
- MonthlyCharges
- tenure
- TechSupport

O processamento gera scores individuais e informações utilizadas na classificação e priorização dos clientes.

## Estratégia de retenção

O ZeroDrop organiza os clientes em três categorias:

### Agir agora

Clientes que devem receber atenção prioritária da equipe de retenção, considerando risco e critérios financeiros.

### Ação barata

Clientes para os quais são recomendadas abordagens de menor custo, buscando equilibrar investimento e potencial retorno.

### Deixar quieto

Clientes que não apresentam prioridade suficiente para justificar uma intervenção imediata.

As recomendações consideram estimativas de risco, receita, custos de abordagem e possíveis benefícios financeiros.

Os parâmetros financeiros utilizados são hipóteses de simulação para o MVP e não representam dados financeiros reais da Unifique.

## Tecnologias utilizadas

| Camada | Tecnologia |
|--------|------------|
| Frontend | Flutter Web e Dart |
| Backend | Java e Spring Boot |
| Machine Learning | Python e Scikit-learn |
| Processamento de dados | Pandas |
| Banco de dados | PostgreSQL |
| Servidor Web | Nginx |
| Infraestrutura | Docker |
| Orquestração | Docker Compose |
| Versionamento | Git e GitHub |
| Migrações de banco | Flyway |
| Gerenciamento de dependências Java | Maven |

## Arquitetura

O projeto utiliza uma arquitetura com serviços separados, executados em containers Docker.

```mermaid
flowchart TD
    U[Usuário] --> F[Flutter Web + Nginx]
    F -->|Requisições REST /api| A[Java Spring Boot]
    A --> DB[(PostgreSQL)]
    P[Python - Data Job] --> DB
    CSV[IBM Telco Customer Churn] --> P
```

### Fluxo de funcionamento

1. O PostgreSQL é inicializado.
2. O serviço Python aguarda a disponibilidade do banco.
3. O dataset é carregado e processado.
4. O modelo de Machine Learning gera os scores de churn.
5. Os dados processados são armazenados no PostgreSQL.
6. O serviço Python encerra sua execução.
7. A API Java é inicializada.
8. O Flyway executa as migrações necessárias.
9. O frontend Flutter é disponibilizado pelo Nginx.
10. O usuário acessa o sistema pelo navegador.

## Infraestrutura Docker

A infraestrutura é composta por quatro serviços.

| Serviço | Container | Responsabilidade |
|---------|-----------|------------------|
| db | zerodrop_db | Banco de dados PostgreSQL |
| data-job | zerodrop_data_job | Processamento de dados e Machine Learning |
| api | zerodrop_api | Backend Java Spring Boot |
| frontend | zerodrop_frontend | Flutter Web e Nginx |

### Características da infraestrutura

- Containers independentes.
- Rede interna gerenciada pelo Docker Compose.
- Healthcheck do PostgreSQL.
- Controle de dependências entre serviços.
- Processamento inicial automatizado.
- Volume persistente para o banco de dados.
- Builds em múltiplos estágios para Java e Flutter.
- Proxy reverso com Nginx.
- Configuração por variáveis de ambiente.
- Execução local sem dependência de serviços em nuvem.

### Comunicação entre os serviços

```mermaid
flowchart LR
    B[Navegador] -->|localhost:3000| F[Flutter + Nginx]
    F -->|api:8080| A[Java API]
    A -->|db:5432| D[(PostgreSQL)]
    P[Python Data Job] -->|db:5432| D
```

O Nginx disponibiliza os arquivos estáticos do Flutter Web e encaminha as requisições realizadas em `/api` para o backend Java através da rede interna do Docker.

Essa configuração permite que o frontend e a API se comuniquem sem a necessidade de configurar endereços manualmente no código Flutter.

## Estrutura do projeto

```text
zerodrop/
│
├── .github/
│   └── workflows/
│
├── api-java/
│   └── zerodrop/
│       ├── src/
│       ├── .mvn/
│       ├── .dockerignore
│       ├── Dockerfile
│       ├── pom.xml
│       ├── mvnw
│       ├── mvnw.cmd
│       └── API_DOCS.md
│
├── app-flutter/
│   └── zerodrop_flutter/
│       ├── lib/
│       ├── web/
│       ├── test/
│       ├── .dockerignore
│       ├── Dockerfile
│       ├── nginx.conf
│       ├── pubspec.yaml
│       ├── pubspec.lock
│       └── API_INTEGRATION.md
│
├── data-python/
│   ├── data/
│   │   └── Telco-Customer-Churn.csv
│   ├── .dockerignore
│   ├── Dockerfile
│   ├── main.py
│   ├── requirements.txt
│   ├── requirements-docker.txt
│   └── zerodrop_dados_modelo.ipynb
│
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

## Como executar o projeto

### Pré-requisitos

- Git.
- Docker.
- Docker Compose V2.
- Conexão com a internet para o primeiro build.

Para usuários Windows, recomenda-se utilizar o Docker Desktop.

Não é necessário instalar Java, Maven, Python, Flutter ou PostgreSQL individualmente na máquina.

### 1. Clone o repositório

```bash
git clone https://github.com/feeroepcke/zerodrop.git
```

### 2. Acesse a pasta do projeto

```bash
cd zerodrop
```

### 3. Configure as variáveis de ambiente

Esta etapa é opcional, pois o Docker Compose possui valores padrão para execução local.

No Windows CMD:

```cmd
copy .env.example .env
```

No Linux ou macOS:

```bash
cp .env.example .env
```

### 4. Inicialize o sistema

Certifique-se de que o Docker está em execução.

```bash
docker compose up --build -d
```

Na primeira execução, o Docker realizará o download das imagens e dependências necessárias, além da compilação do backend Java e do frontend Flutter.

O primeiro build pode demorar consideravelmente, dependendo da conexão com a internet e dos recursos disponíveis na máquina.

As próximas execuções tendem a ser mais rápidas devido ao cache do Docker.

### 5. Verifique os containers

```bash
docker compose ps -a
```

O resultado esperado é:

| Container | Status esperado |
|-----------|-----------------|
| zerodrop_db | Up (healthy) |
| zerodrop_data_job | Exited (0) |
| zerodrop_api | Up |
| zerodrop_frontend | Up |

O status `Exited (0)` do serviço Python é esperado e indica que o processamento dos dados foi concluído com sucesso.

### 6. Acesse o sistema

| Serviço | Endereço |
|---------|----------|
| Frontend | http://localhost:3000 |
| API Java | http://localhost:8080 |
| Resumo da fila | http://localhost:8080/api/queue/summary |

O PostgreSQL é acessível internamente pelos containers através da porta 5432, sem exposição direta ao host.

## Variáveis de ambiente

As configurações padrão estão disponíveis no arquivo `.env.example`.

```env
DB_HOST=db
DB_PORT=5432
DB_NAME=zerodrop
DB_USER=zerodrop_user
DB_PASSWORD=change_me_local
API_PORT=8080
WEB_PORT=3000
```

Essas configurações são destinadas ao ambiente local de desenvolvimento e demonstração do MVP.

Para ambientes de produção, recomenda-se utilizar credenciais seguras e mecanismos apropriados de gerenciamento de segredos.

## API REST

O backend Java disponibiliza endpoints para consulta de clientes, scores, filas e gerenciamento de ações de retenção.

### Principais endpoints

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | /api/clients | Consulta de clientes |
| GET | /api/queue | Consulta da fila priorizada |
| GET | /api/queue/summary | Indicadores da fila |
| GET | /api/queue/{customerId} | Informações detalhadas do cliente |
| GET | /api/catalog | Catálogo de ações de retenção |
| POST | /api/actions | Registro de uma abordagem |

A documentação completa da API está disponível em:

[Documentação da API Java](api-java/zerodrop/API_DOCS.md)

A documentação de integração com o frontend está disponível em:

[Integração Flutter e API](app-flutter/zerodrop_flutter/API_INTEGRATION.md)

### Testando a API

```bash
curl http://localhost:8080/api/queue/summary
```

Também é possível consultar a API através do proxy reverso do Nginx:

```bash
curl http://localhost:3000/api/queue/summary
```

Exemplo de resposta obtida na validação inicial:

```json
{
  "totalClients": 7043,
  "actNow": 1772,
  "lowCostAction": 341,
  "leaveAlone": 4930,
  "highRiskNotApproached": 1772,
  "clientsWithoutApproach": 7043,
  "pendingApproaches": 0,
  "concludedApproaches": 0,
  "actionsLoggedToday": 0
}
```

## Banco de dados

O PostgreSQL é responsável pelo armazenamento dos dados processados e das informações operacionais do sistema.

### Principais tabelas

| Tabela | Responsabilidade |
|--------|------------------|
| clientes | Informações dos clientes |
| scores | Scores de churn e priorização |
| acao_catalogo | Catálogo de ações recomendadas |
| acoes | Registro das abordagens realizadas |

O serviço Python é responsável pela geração inicial dos dados, enquanto o backend Java gerencia as operações da aplicação.

As migrações do backend são controladas pelo Flyway.

### Persistência

O banco utiliza o volume Docker:

```text
zerodrop_pgdata
```

O volume permite preservar os arquivos do banco de dados mesmo após a remoção dos containers.

Entretanto, o serviço de processamento Python pode recriar tabelas de dados quando executado novamente. A preservação integral das informações após novos processamentos deve ser validada antes de uma utilização em produção.

## Comandos úteis

### Iniciar o ambiente

```bash
docker compose up -d
```

### Reconstruir as imagens

```bash
docker compose up --build -d
```

### Reconstruir somente o frontend

```bash
docker compose build frontend
```

### Reconstruir somente o backend

```bash
docker compose build api
```

### Visualizar os containers

```bash
docker compose ps -a
```

### Visualizar todos os logs

```bash
docker compose logs -f
```

### Visualizar logs do backend

```bash
docker compose logs -f api
```

### Visualizar logs do frontend

```bash
docker compose logs -f frontend
```

### Visualizar logs do processamento Python

```bash
docker compose logs data-job
```

### Visualizar logs do PostgreSQL

```bash
docker compose logs -f db
```

### Consultar a quantidade de clientes

```bash
docker compose exec db psql -U zerodrop_user -d zerodrop -c "SELECT COUNT(*) FROM clientes;"
```

### Parar o ambiente

```bash
docker compose stop
```

### Remover os containers

```bash
docker compose down
```

### Remover containers e volumes

```bash
docker compose down -v
```

**Atenção:** o comando acima remove os volumes e apaga os dados persistidos no banco de dados.

Utilize somente quando desejar reinicializar completamente o ambiente.

## Solução de problemas

### O Docker não está respondendo

Verifique se o Docker Desktop está aberto e se o Docker Engine está em execução.

```bash
docker info
```

### A porta 3000 ou 8080 está ocupada

Altere as portas externas no arquivo `.env`.

Exemplo:

```env
API_PORT=8081
WEB_PORT=3001
```

Reinicie os containers:

```bash
docker compose down
docker compose up -d
```

A comunicação interna entre o Nginx e a API continuará utilizando a porta 8080 do container Java.

### O serviço Python aparece como Exited

Se o código de saída for `0`, o comportamento é esperado.

Caso apresente outro código, consulte:

```bash
docker compose logs data-job
```

### O frontend não consegue consultar a API

Verifique se o backend está em execução:

```bash
docker compose ps -a
```

Consulte os logs:

```bash
docker compose logs api
docker compose logs frontend
```

Teste a comunicação através do Nginx:

```bash
curl http://localhost:3000/api/queue/summary
```

### O primeiro build está demorando

A compilação inicial do Flutter e do Java pode exigir o download de uma quantidade significativa de dependências.

Após o primeiro build, o Docker poderá reutilizar as camadas armazenadas em cache.

## Validação do MVP

Durante o desenvolvimento, foram validados:

- Build das imagens Docker.
- Inicialização dos quatro serviços.
- Healthcheck do PostgreSQL.
- Processamento dos dados pelo Python.
- Comunicação entre Java e PostgreSQL.
- Compilação do Flutter Web.
- Inicialização do Nginx.
- Comunicação entre Nginx e API Java.
- Consulta dos indicadores da fila.
- Disponibilidade dos 7.043 clientes processados.

## Melhorias futuras

- Implementação de autenticação e autorização.
- Integração com sistemas CRM.
- Monitoramento e observabilidade dos serviços.
- Automação de testes e pipelines CI/CD.
- Versionamento e monitoramento dos modelos de Machine Learning.
- Processamento incremental dos dados.
- Aprimoramento da persistência durante reprocessamentos.
- Versionamento fixo das imagens e dependências.
- Implantação em ambiente de produção.
- Integração com bases de dados reais de telecomunicações.
- Acompanhamento da efetividade das ações de retenção.

## Equipe

Projeto desenvolvido colaborativamente durante o Hackathon +Devs2Blu.

- Fernanda Maria Roepcke
- Duda
- Mari
- Gabriel

O desenvolvimento foi dividido entre infraestrutura e DevOps, processamento de dados e Machine Learning, backend e frontend.

## Contexto acadêmico

Este projeto foi desenvolvido como um MVP para fins educacionais e de demonstração durante o Hackathon +Devs2Blu.

A solução utiliza uma base de dados pública e parâmetros financeiros simulados, não representando informações reais de clientes da Unifique.

## ZeroDrop

**Predict. Prioritize. Retain.**

Transformando dados em decisões e decisões em retenção.
