# ZeroDrop

### Predict. Prioritize. Retain.

Plataforma de inteligência preditiva para retenção de clientes, desenvolvida durante o Hackathon +Devs2Blu, com desafio proposto pela Unifique.

---

## Sobre o projeto

O ZeroDrop é uma solução que utiliza Machine Learning e análise de dados para identificar clientes com maior probabilidade de cancelamento, priorizar atendimentos e recomendar estratégias de retenção considerando o impacto financeiro de cada decisão.

A plataforma busca transformar uma abordagem reativa de atendimento em uma estratégia preventiva, orientada por dados.

## Problema

Empresas de telecomunicações enfrentam desafios relacionados à perda de clientes, à identificação antecipada de riscos de cancelamento e à utilização eficiente dos recursos destinados à retenção.

Nem todos os clientes apresentam o mesmo risco ou retorno financeiro potencial. Por isso, identificar quem deve receber atenção prioritária é fundamental para uma operação eficiente.

## Solução

O ZeroDrop integra inteligência preditiva, análise financeira e gestão operacional em uma única plataforma.

A solução considera não apenas a probabilidade de cancelamento, mas também o valor financeiro do cliente e o retorno esperado das ações de retenção.

## Funcionalidades

- Previsão de probabilidade de churn.
- Classificação e priorização de clientes.
- Fila por risco de cancelamento.
- Fila por receita em risco.
- Identificação dos principais fatores de risco.
- Recomendações de estratégias de retenção.
- Estimativa de retorno financeiro das ações.
- Catálogo de ações de retenção.
- Registro e acompanhamento de atendimentos.
- Consulta individual de clientes.
- Indicadores de efetividade das ações.

## Machine Learning

O modelo preditivo foi desenvolvido em Python utilizando aprendizado supervisionado e o algoritmo de Regressão Logística.

A base utilizada é o dataset IBM Telco Customer Churn, que contém informações históricas sobre clientes de telecomunicações.

### Variáveis utilizadas

| Variável | Descrição |
|---|---|
| Contract | Tipo de contrato |
| MonthlyCharges | Valor da mensalidade |
| tenure | Tempo de permanência do cliente |
| TechSupport | Suporte técnico contratado |

### Pipeline de dados

1. Carregamento e análise do dataset.
2. Limpeza e preparação dos dados.
3. Separação entre treinamento e teste.
4. Transformação e normalização das variáveis.
5. Treinamento do modelo.
6. Avaliação do desempenho.
7. Geração dos scores individuais.
8. Identificação dos fatores de risco.
9. Cálculo dos indicadores financeiros.
10. Armazenamento dos resultados no PostgreSQL.

O processamento é executado automaticamente pelo serviço Python, sem dependência de APIs externas de inteligência artificial.

### Explicabilidade

A solução utiliza as contribuições individuais das variáveis e os coeficientes da regressão logística para identificar os principais fatores associados ao risco previsto de cancelamento.

Isso permite apresentar informações interpretáveis para auxiliar os atendentes na tomada de decisão.

## Inteligência financeira

O ZeroDrop incorpora uma camada de análise financeira para apoiar a priorização dos clientes e a seleção das estratégias de retenção.

São considerados indicadores como:

- Probabilidade de cancelamento.
- Margem anual estimada do cliente.
- Receita em risco.
- Custo de contato.
- Custo da oferta.
- Taxa estimada de retenção.
- Lucro esperado da ação.

### Filas operacionais

| Fila | Objetivo |
|---|---|
| Agir agora | Priorizar clientes de alto risco com retorno financeiro esperado positivo |
| Ação barata | Aplicar estratégias de menor custo |
| Deixar quieto | Monitorar clientes fora da faixa prioritária |

As premissas financeiras utilizadas são parâmetros de simulação e não representam dados financeiros reais da Unifique.

## Arquitetura

A aplicação é organizada em componentes independentes, com responsabilidades separadas entre processamento de dados, persistência, API e interface.

```mermaid
flowchart TD
    U[Usuario] --> F[Flutter Web]
    F --> A[Java / Spring Boot]
    A <--> DB[(PostgreSQL)]
    CSV[Dataset IBM Telco] --> P[Python Data Job]
    P --> ML[Modelo de Machine Learning]
    ML --> P
    P --> DB
```

### Componentes

| Componente | Responsabilidade |
|---|---|
| Flutter | Interface e interação com o usuário |
| Java API | Regras de negócio e disponibilização dos dados |
| Python Data Job | Processamento, treinamento e geração de scores |
| PostgreSQL | Persistência dos dados |
| Flyway | Gerenciamento das migrações do banco |
| Docker Compose | Orquestração dos serviços |

## Tecnologias utilizadas

### Frontend

- Flutter
- Dart

### Backend

- Java 25
- Spring Boot
- Spring Data JPA
- Maven
- Hibernate
- Flyway

### Data Science e Machine Learning

- Python 3.12
- Pandas
- NumPy
- Scikit-learn
- SQLAlchemy
- Jupyter Notebook

### Banco de dados

- PostgreSQL 16

### DevOps e infraestrutura

- Docker
- Docker Compose
- Multi-stage builds
- Health checks
- Variáveis de ambiente
- Volumes persistentes
- Redes internas Docker
- Git
- GitHub

## Estrutura do repositório

```text
zerodrop/
├── .github/
│   └── workflows/
├── api-java/
│   └── zerodrop/
│       ├── src/
│       │   ├── main/
│       │   └── test/
│       ├── .mvn/
│       ├── .dockerignore
│       ├── Dockerfile
│       ├── API_DOCS.md
│       ├── mvnw
│       └── pom.xml
├── app-flutter/
├── data-python/
│   ├── data/
│   │   └── Telco-Customer-Churn.csv
│   ├── Dockerfile
│   ├── main.py
│   ├── requirements.txt
│   ├── requirements-docker.txt
│   └── zerodrop_dados_modelo.ipynb
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

## Infraestrutura e containerização

O ZeroDrop utiliza Docker Compose para padronizar o ambiente de execução e reduzir a necessidade de configurações manuais.

A infraestrutura foi projetada para permitir a execução local do projeto sem a instalação individual de Java, Maven, Python ou PostgreSQL.

### Ordem de inicialização

```mermaid
flowchart TD
    A[PostgreSQL] --> B{Banco saudavel?}
    B -->|Sim| C[Python Data Job]
    C --> D{Processamento concluido?}
    D -->|Sim| E[Java API]
    E -.-> F[Interface Flutter - Integracao planejada]
```

O serviço Python é executado como um job de processamento, sendo responsável por preparar os dados antes da inicialização da API.

A API Java utiliza o Flyway para gerenciar suas migrações de banco de dados.

Os serviços se comunicam através da rede interna do Docker Compose, e os dados do PostgreSQL são armazenados em um volume persistente.

### Estratégias de infraestrutura

- Multi-stage build para compilação e execução da API Java.
- Health check para verificar a disponibilidade do PostgreSQL.
- Controle da ordem de inicialização dos serviços.
- Isolamento dos componentes em containers independentes.
- Configuração por variáveis de ambiente.
- Persistência de dados através de volumes Docker.
- Comunicação entre serviços por rede interna.
- Exposição local das portas necessárias.
- Padronização do ambiente de desenvolvimento.

## Como executar

### Pré-requisitos

- Git
- Docker
- Docker Compose
- Conexão com a internet para o primeiro build

No Windows, recomenda-se utilizar o Docker Desktop.

### 1. Clonar o repositório

```bash
git clone https://github.com/feeroepcke/zerodrop.git
cd zerodrop
```

### 2. Configurar as variáveis de ambiente

O arquivo `.env.example` contém as configurações de referência do ambiente local.

No Linux ou Git Bash:

```bash
cp .env.example .env
```

No Windows CMD:

```cmd
copy .env.example .env
```

As configurações podem ser personalizadas através do arquivo `.env`.

### 3. Construir e inicializar os serviços

```bash
docker compose up --build -d
```

A primeira execução pode levar alguns minutos devido ao download das imagens e das dependências necessárias.

### 4. Verificar os containers

```bash
docker compose ps -a
```

Status esperado:

| Container | Status |
|---|---|
| zerodrop_db | Up (healthy) |
| zerodrop_data_job | Exited (0) |
| zerodrop_api | Up |

O serviço de processamento Python deve encerrar com código de saída 0 após concluir suas operações.

### 5. Acessar os serviços

| Serviço | Endereço |
|---|---|
| API Java | http://localhost:8080 |
| Interface Web | http://localhost:3000 (integração planejada) |

### 6. Consultar os logs

```bash
docker compose logs -f
```

Logs da API Java:

```bash
docker compose logs -f api
```

Logs do processamento Python:

```bash
docker compose logs data-job
```

Logs do PostgreSQL:

```bash
docker compose logs db
```

### 7. Encerrar a aplicação

```bash
docker compose down
```

O volume do PostgreSQL é preservado ao encerrar os containers.

### 8. Reinicializar completamente o ambiente

```bash
docker compose down -v
docker compose up --build -d
```

**Atenção:** a opção `-v` remove o volume do banco de dados, apagando os dados e atendimentos registrados anteriormente.

## Banco de dados

| Tabela | Responsabilidade |
|---|---|
| clientes | Informações dos clientes |
| scores | Previsões, fatores de risco e indicadores financeiros |
| acao_catalogo | Catálogo de estratégias de retenção |
| acoes | Registro das ações realizadas |

As tabelas `clientes`, `scores` e `acao_catalogo` são geradas pelo processamento Python.

A tabela `acoes` é criada através das migrações Flyway da API Java.

O processamento Python substitui suas três tabelas a cada execução. A compatibilidade desse comportamento com as migrações e os relacionamentos do banco deve ser validada.

## Documentação da API

A documentação dos endpoints está disponível em:

[API_DOCS.md](api-java/zerodrop/API_DOCS.md)

A API é responsável por disponibilizar informações sobre clientes, scores, filas de priorização, catálogo de estratégias e ações de retenção.

## Diferenciais

- Modelo próprio de Machine Learning.
- Independência de APIs externas de inteligência artificial.
- Priorização baseada em risco e impacto financeiro.
- Explicabilidade das previsões.
- Recomendações orientadas por dados.
- Integração entre inteligência preditiva e operação.
- Arquitetura modular.
- Infraestrutura containerizada.
- Ambiente de execução padronizado.

## Evoluções futuras

- Integração com sistemas CRM.
- Processamento automatizado de novos dados.
- Monitoramento do desempenho do modelo.
- Monitoramento da infraestrutura.
- Pipeline de CI/CD.
- Autenticação e controle de acesso.
- Implantação em ambiente cloud.
- Validação das estratégias com dados empresariais reais.

## Equipe

Projeto desenvolvido colaborativamente, com divisão de responsabilidades entre:

- Data Science e Machine Learning.
- Backend e regras de negócio.
- Frontend e experiência do usuário.
- DevOps, infraestrutura e integração.

## Status do projeto

MVP em desenvolvimento para demonstração e validação de conceito durante o Hackathon +Devs2Blu.

A integração completa dos serviços, a containerização do frontend e os testes de execução em um ambiente limpo estão em andamento.

As previsões e estimativas financeiras são baseadas em dados históricos e premissas de simulação, necessitando de validação adicional antes da utilização em produção.

---

**ZeroDrop — Predict. Prioritize. Retain.**
