# SPRINT 07 — DOCUMENTO DE ARQUITETURA E PLANEJAMENTO JIRA

## 1. Contexto do Projeto
O sistema original consiste em uma aplicação monolítica desktop/console em Java para **Gestão Financeira Pessoal**, permitindo controle de usuários, contas bancárias, lançamentos (receitas e despesas), metas e limites de gastos por categoria, assinaturas recorrentes, simulações de investimentos e dívidas, além de relatórios comparativos mensais.

Para atender aos requisitos da **Sprint 07**, projetou-se a arquitetura completa decomposta em microsserviços orientados ao domínio de negócio (*Domain-Driven Design*), selecionando **três microsserviços essenciais e de responsabilidades distintas** para implementação nesta sprint.

---

## 2. Parte I — Definição da Arquitetura Completa

### 2.1. Identificação dos Microsserviços do Sistema

| Microsserviço | Responsabilidade Principal | Funcionalidades Oferecidas | Dados sob sua Responsabilidade | Principais Operações (API REST) | Dependências e Comunicação | Status na Sprint 07 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Account & Transaction Service** (`account-service`) | Gestão de contas bancárias, saldos e histórico de movimentações financeiras. | - Cadastro e consulta de contas<br>- Lançamento de créditos (receitas) e débitos (despesas)<br>- Extrato e atualização de saldo em tempo real | Contas bancárias (ID, banco, agência, número, saldo), Lançamentos (ID, descrição, valor, tipo: ENTRADA/SAIDA, data/hora) | `GET /contas`<br>`GET /contas/{id}`<br>`POST /contas`<br>`POST /contas/{id}/lancamentos`<br>`GET /contas/{id}/extrato` | Nenhuma dependência direta de outros serviços. Atua como provedor para registro de débitos de assinaturas. | **SELECIONADO PARA IMPLEMENTAÇÃO** |
| **2. Budget & Goals Service** (`budget-service`) | Gestão de orçamentos, tetos de gastos e controle de metas financeiras por categoria. | - Definição de limites orçamentários por categoria<br>- Registro de despesas orçamentárias<br>- Alertas de estouro de teto de gastos | Metas orçamentárias (ID, categoria, valorLimite, valorGasto, statusAlerta) | `GET /metas`<br>`GET /metas/{categoria}`<br>`POST /metas`<br>`POST /metas/{categoria}/gastos`<br>`GET /metas/alertas` | Consome eventos ou consultas de transações categorizadas para monitorar limites. | **SELECIONADO PARA IMPLEMENTAÇÃO** |
| **3. Subscription Service** (`subscription-service`) | Controle e processamento de serviços por assinatura recorrente. | - Cadastro e cancelamento de assinaturas ativas<br>- Cálculo do custo fixo mensal recorrente<br>- Disparo do débito/lançamento automático da mensalidade | Assinaturas (ID, nomeServico, valorMensal, diaVencimento, ativa, idContaDebito) | `GET /assinaturas`<br>`POST /assinaturas`<br>`PUT /assinaturas/{id}/status`<br>`POST /assinaturas/{id}/processar-cobranca`<br>`GET /assinaturas/total-mensal` | **Comunicação REST Síncrona** com o `account-service` para efetuar o lançamento de débito na conta bancária vinculada. | **SELECIONADO PARA IMPLEMENTAÇÃO** |
| **4. Auth & User Service** (`user-service`) | Cadastro, perfil e autenticação de usuários. | - Registro de usuários<br>- Login e emissão de tokens JWT<br>- Validação de credenciais | Usuários (ID, nome, email, hashSenha, perfil, dataCriacao) | `POST /auth/register`<br>`POST /auth/login`<br>`GET /users/{id}` | Provedor de identidade para o API Gateway validar tokens. | *Previsto na Arquitetura Completa* |
| **5. Investment & Debt Service** (`investment-service`) | Simulações financeiras de investimentos e cálculo de amortização de dívidas. | - Portfólio de investimentos recomendados por perfil<br>- Projeção de rendimento com juros compostos<br>- Simulação de parcelas e juros de dívidas | Tipos de Investimentos, Portfólios por Perfil (Conservador, Moderado, Arrojado), Simulações de Dívidas | `GET /investimentos/sugestoes`<br>`POST /investimentos/simular`<br>`POST /dividas/simular` | Pode consultar saldo disponível no `account-service`. | *Previsto na Arquitetura Completa* |
| **6. Analytics & Insights Service** (`analytics-service`) | Relatórios consolidados, comparativo entre meses e geração de insights de economia. | - Comparação de receitas vs despesas mês a mês<br>- Cálculo de taxa de poupança<br>- Sugestões de corte de gastos | Resumos mensais consolidados, Indicadores financeiros históricos | `GET /analytics/resumo-mensal`<br>`GET /analytics/comparativo`<br>`GET /analytics/insights` | Consulta dados consolidados de `account-service` e `budget-service`. | *Previsto na Arquitetura Completa* |

---

### 2.2. Diagrama da Arquitetura Completa

```mermaid
flowchart TB
    subgraph Clientes ["Aplicações Clientes"]
        WEB["Frontend Web (SPA / React)"]
        MOBILE["Mobile App (Flutter / Android)"]
    end

    subgraph PerimetroSeguranca ["Perímetro de Rede & Roteamento"]
        GATEWAY["API Gateway (Roteamento, Rate-Limit, Auth Check)"]
        AUTH_SRV["Auth & User Service\n(Porta 8080)\n[Previsto]"]
        DB_AUTH[("DB Usuários")]
        AUTH_SRV --- DB_AUTH
    end

    subgraph MicroservicosSprint ["Microsserviços Implementados na Sprint 07"]
        subgraph ServicoContas ["1. Account & Transaction Service (Porta 8081)"]
            SRV_ACCOUNT["API REST Contas & Transações"]
            DB_ACCOUNT[("DB Contas & Extrato\n(Isolado)")]
            SRV_ACCOUNT --- DB_ACCOUNT
        end

        subgraph ServicoMetas ["2. Budget & Goals Service (Porta 8082)"]
            SRV_BUDGET["API REST Metas & Limites"]
            DB_BUDGET[("DB Orçamentos & Metas\n(Isolado)")]
            SRV_BUDGET --- DB_BUDGET
        end

        subgraph ServicoAssinaturas ["3. Subscription Service (Porta 8083)"]
            SRV_SUB["API REST Assinaturas Recorrentes"]
            DB_SUB[("DB Assinaturas\n(Isolado)")]
            SRV_SUB --- DB_SUB
        end
    end

    subgraph MicroservicosFuturos ["Microsserviços Previstos (Fases Posteriores)"]
        subgraph ServicoInvestimentos ["4. Investment & Debt Service (Porta 8084)"]
            SRV_INV["API REST Investimentos & Dívidas"]
            DB_INV[("DB Investimentos")]
            SRV_INV --- DB_INV
        end

        subgraph ServicoAnalytics ["5. Analytics & Insights Service (Porta 8085)"]
            SRV_ANALYTICS["API REST Analytics & Resumo"]
            DB_ANALYTICS[("DB Data Mart")]
            SRV_ANALYTICS --- DB_ANALYTICS
        end
    end

    %% Roteamento do Gateway
    WEB --> GATEWAY
    MOBILE --> GATEWAY
    GATEWAY -. Validação de Token .-> AUTH_SRV
    GATEWAY --> SRV_ACCOUNT
    GATEWAY --> SRV_BUDGET
    GATEWAY --> SRV_SUB
    GATEWAY --> SRV_INV
    GATEWAY --> SRV_ANALYTICS

    %% Comunicação entre Microsserviços na Sprint 07
    SRV_SUB -->|"HTTP POST /contas/{id}/lancamentos\n(Comunicação REST Inter-serviços)"| SRV_ACCOUNT

    %% Estilos visuais
    classDef implementado fill:#d4edda,stroke:#28a745,stroke-width:3px,color:#155724;
    classDef previsto fill:#f8f9fa,stroke:#6c757d,stroke-width:1px,stroke-dasharray: 5 5,color:#495057;
    classDef infra fill:#e8f4fd,stroke:#0d6efd,stroke-width:2px,color:#084298;

    class SRV_ACCOUNT,SRV_BUDGET,SRV_SUB implementado;
    class SRV_INV,SRV_ANALYTICS,AUTH_SRV previsto;
    class GATEWAY infra;
```

> **Destaque Visual:** Os três blocos em **verde sólido** (`Account & Transaction Service`, `Budget & Goals Service` e `Subscription Service`) são os serviços selecionados e implementados nesta Sprint 07, com bancos de dados 100% isolados e comunicação REST direta entre eles.

---

### 2.3. Justificativa Arquitetural

#### 1. Por que o sistema foi dividido nesses microsserviços?
O sistema original agregava no mesmo processo a gestão bancária, regras de teto orçamentário, controle de contratos de assinaturas e simulações financeiras. A separação em microsserviços foi realizada seguindo o conceito de **Bounded Contexts (Contextos Delimitados)** do DDD:
- O ciclo de vida de uma **conta e seu saldo** é transacional e crítico para o cliente.
- O ciclo de vida de um **orçamento/meta** é consultivo e analítico, mudando com frequência de acordo com o planejamento do usuário.
- O ciclo de vida de **assinaturas** possui natureza de cobrança periódica e agendada.
Dividir esses contextos permite escalar independentemente o serviço de transações sem sobrecarregar serviços de menor volume, além de evitar acoplamento de código.

#### 2. Quais critérios foram utilizados para separar suas responsabilidades?
- **Princípio da Responsabilidade Única (SRP em nível de serviço):** Cada serviço gerencia exclusivamente uma capacidade de negócio do domínio financeiro.
- **Frequência de Mudança e Escalabilidade:** Operações de extrato e débito ocorrem em alta frequência; definição de metas e simulação de dívidas ocorrem com menor frequência.
- **Autonomia de Implantação (Deploy Independente):** Um bug ou atualização no cálculo de projeção de investimentos ou em regras de alerta de metas não derruba o processamento de débitos ou a consulta de saldo bancário.

#### 3. Quais microsserviços precisam se comunicar e como ocorrerá essa comunicação?
- **Quem se comunica:** O `Subscription Service` precisa se comunicar com o `Account & Transaction Service`.
- **Como ocorre:** Através de uma **chamada REST síncrona via HTTP/JSON**. Quando o usuário ou um agendador aciona o processamento da cobrança de uma assinatura ativa (`POST /assinaturas/{id}/processar-cobranca`), o `subscription-service` faz uma requisição HTTP `POST` para `http://localhost:8081/contas/{contaId}/lancamentos` com o payload:
  ```json
  {
    "descricao": "Cobrança de Assinatura: Netflix",
    "valor": 55.90,
    "tipo": "SAIDA"
  }
  ```
- **Tratamento de Falhas:** O `subscription-service` valida se a conta de débito existe e se o saldo é suficiente. Caso o `account-service` esteja indisponível (retornando erro 503/timeout), a assinatura **não** é dada como liquidada no mês, registrando log de contingência e retornando mensagem clara ao usuário.

#### 4. Como será definida a responsabilidade sobre os dados?
- Adota-se o padrão **Database per Service**:
  - `account-service` é o único detentor das tabelas/coleções de contas e lançamentos.
  - `budget-service` detém unicamente metas e limites por categoria.
  - `subscription-service` armazena apenas dados contratuais da assinatura e o identificador (`contaId`) da conta associada.
- **Regra estrita:** É terminantemente proibido o acesso direto ao banco ou memória de outro serviço. Toda informação necessária deve ser trafegada via endpoints REST oficiais.

#### 5. Quais benefícios e dificuldades essa arquitetura apresenta para o projeto?
- **Benefícios:**
  - *Desacoplamento e Independência:* Equipes podem evoluir, testar e publicar cada serviço separadamente.
  - *Resiliência:* Falhas em serviços secundários (como orçamentos ou assinaturas) não afetam a disponibilidade de consulta de saldo e extrato bancário.
  - *Testabilidade Aprimorada:* Serviços menores facilitam testes unitários focados nas regras de negócio com isolamento via Mockito.
- **Dificuldades (Trade-offs):**
  - *Consistência Eventual e Transações Distribuídas:* Se o débito na conta falhar após o processamento da assinatura, é necessário mecanismo de compensação.
  - *Latência e Falhas de Rede:* Chamadas HTTP inter-serviços introduzem possíveis pontos de latência e exigem tratamento de timeouts e retries.

---

## 3. Parte VI — Planejamento e Gerenciamento da Sprint no Jira

Para garantir rastreabilidade completa e atender integralmente aos requisitos da seção 7 do enunciado, estruturou-se o backlog de atividades da **Sprint 07** no formato padrão do Jira:

### 3.1. Quadro Kanban / Scrum da Sprint 07

| ID da Tarefa | Título da Atividade | Descrição / Critérios de Aceitação | Responsável | Status Atual |
| :--- | :--- | :--- | :--- | :--- |
| **ENG-701** | Definição da Arquitetura e Bounded Contexts | Mapear todas as capacidades de negócio do sistema financeiro, definindo responsabilidades, fronteiras e contratos. | Equipe Arq | **Done** |
| **ENG-702** | Elaboração do Diagrama Arquitetural Completo | Criar diagrama arquitetural com aplicação cliente, Gateway, microsserviços previstos, bancos isolados e destaque para os 3 da Sprint. | Arquiteto | **Done** |
| **ENG-703** | Documentação e Justificativa das Decisões Arquiteturais | Elaborar documento justificando a divisão de microsserviços, critérios DDD, padrão Database-per-Service e tratamento de falhas. | Analista Req | **Done** |
| **ENG-704** | Implementação do Microsserviço de Contas (`account-service`) | Desenvolver aplicação REST independente na porta 8081 com endpoints de CRUD de contas, lançamentos e extrato com validações. | Dev Backend 1 | **To Do** |
| **ENG-705** | Implementação do Microsserviço de Metas (`budget-service`) | Desenvolver aplicação REST independente na porta 8082 com endpoints para definição de metas e cálculo de limites e alertas de estouro. | Dev Backend 2 | **To Do** |
| **ENG-706** | Implementação do Microsserviço de Assinaturas (`subscription-service`) | Desenvolver aplicação REST independente na porta 8083 para cadastro e controle de assinaturas e cálculo de despesas fixas. | Dev Backend 3 | **To Do** |
| **ENG-707** | Implementação da Comunicação REST Inter-Serviços | Implementar cliente HTTP no `subscription-service` para realizar débitos no `account-service` com tratamento de falhas e HTTP status. | Dev Backend 1 & 3 | **To Do** |
| **ENG-708** | Implementação dos Mecanismos de Persistência Isolados | Configurar repositórios e armazenamento independente para cada microsserviço garantindo que nenhum acesse dados do outro. | Dev Backend 2 | **To Do** |
| **ENG-709** | Desenvolvimento dos Testes Unitários do `account-service` | Criar pelo menos 4 testes unitários com JUnit 5 cobrindo regras de saldo insuficiente, depósito válido, saque válido e conta inexistente. | QA / Dev 1 | **To Do** |
| **ENG-710** | Desenvolvimento dos Testes Unitários do `budget-service` | Criar pelo menos 4 testes unitários com JUnit 5 cobrindo metas válidas, extrapolação de limite, rejeição de valor negativo e atualização de gastos. | QA / Dev 2 | **To Do** |
| **ENG-711** | Desenvolvimento dos Testes Unitários do `subscription-service` | Criar pelo menos 4 testes unitários com JUnit 5 cobrindo cálculo total, ativação/desativação, mock de débito com sucesso e falha no serviço externo. | QA / Dev 3 | **To Do** |
| **ENG-712** | Execução Automatizada dos Testes e Geração de Evidências | Executar suíte completa de testes unitários e gerar relatório de aprovação de 100% dos cenários (mínimo 12 testes). | QA Lead | **To Do** |
| **ENG-713** | Testes das APIs REST e Validação de Integração | Testar os endpoints via cURL/Postman demonstrando consultas, alterações, erros 4xx/5xx e fluxo integrado entre serviços. | QA Lead | **To Do** |
| **ENG-714** | Elaboração do Manual de Execução e README.md | Redigir README completo com instruções passo a passo para compilação, inicialização independente dos serviços e execução de testes. | Tech Writer | **To Do** |

---

### 3.2. Padrão de Rastreabilidade Git <-> Jira
Cada commit e pull request deve utilizar a convenção:
- `[ENG-704] feat: implementacao dos endpoints de contas e extrato`
- `[ENG-707] feat: comunicacao rest entre subscription-service e account-service`
- `[ENG-709] test: testes unitarios de regras de saldo e limites no account-service`
