# Gestão de Finanças

### Integrantes e RE:
#### Agatha Cezar     42622
#### Daniel Beiragrande   42815
#### Rafael Noia    
#### Vinicius Eiji      42764
#### Yasmim de Alcantara   42841

# Sistema de Gestão Financeira Pessoal — Arquitetura de Microsserviços
## Sprint 07 — Arquitetura, Implementação e Testes de Microsserviços

Este repositório contém a evolução da aplicação monolítica de Gestão Financeira Pessoal para uma **Arquitetura Baseada em Microsserviços**, atendendo integralmente a todos os requisitos da Sprint 07 da disciplina de Engenharia de Software.

---

## 1. Visão Geral da Arquitetura

O sistema completo foi projetado em 6 microsserviços orientados a domínios de negócio (*Bounded Contexts*), dos quais **três microsserviços essenciais com persistência isolada foram selecionados e implementados**:

1. **`account-service` (Porta 8081):** Gerencia contas bancárias, créditos, débitos e extratos.
2. **`budget-service` (Porta 8082):** Gerencia metas orçamentárias por categoria, consumo de limites e alertas de estouro.
3. **`subscription-service` (Porta 8083):** Gerencia contratos de assinaturas recorrentes e dispara cobranças automáticas através de comunicação REST síncrona com o `account-service`.

> O documento detalhado de arquitetura com diagramas Mermaid, justificativas técnicas e planejamento do Jira está disponível em: [SPRINT07_ARQUITETURA_E_JIRA.md](file:///C:/Users/vinid/Downloads/EngSoft/SPRINT07_ARQUITETURA_E_JIRA.md).

---

## 2. Estrutura do Repositório

```text
EngSoft/
├── microservices/
│   ├── account-service/          # Microsserviço de Contas & Transações (Porta 8081)
│   │   ├── src/main/java/...     # Código-fonte (HttpServer, Service, Models)
│   │   └── src/test/java/...     # 6 Testes Unitários JUnit 5
│   ├── budget-service/           # Microsserviço de Metas & Orçamentos (Porta 8082)
│   │   ├── src/main/java/...     # Código-fonte (HttpServer, Service, Models)
│   │   └── src/test/java/...     # 5 Testes Unitários JUnit 5
│   ├── subscription-service/     # Microsserviço de Assinaturas (Porta 8083)
│   │   ├── src/main/java/...     # Código-fonte e HttpAccountClient (REST)
│   │   └── src/test/java/...     # 6 Testes Unitários com Mock isolado
│   └── lib/                      # JUnit 5 Console Standalone Runner
├── SPRINT07_ARQUITETURA_E_JIRA.md # Parte I (Arquitetura) e Parte VI (Jira)
├── RELATORIO_EVIDENCIAS.md        # Relatório de execução dos testes e das APIs
├── executar_evidencias.ps1        # Script PowerShell para testes automatizados
└── README.md                      # Instruções de execução e catálogo de APIs
```

---

## 3. Catálogo e Documentação das APIs REST (Parte V)

### 3.1. Account Service (Porta 8081)

| Método | Endpoint | Finalidade | Parâmetros / Body | Exemplo de Resposta | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/contas` | Listar todas as contas | Nenhum | `[{"id":"c-1","banco":"Itau","agencia":"0430","numeroConta":"12345-6","saldo":3444.1}]` | `200` |
| `GET` | `/contas/{id}` | Buscar detalhes de uma conta | `id` na URL | `{"id":"c-1","banco":"Itau","saldo":3444.1}` | `200`, `404` |
| `POST` | `/contas` | Cadastrar nova conta | `{"id":"c-3","banco":"Inter","agencia":"0001","numeroConta":"55555-5","saldo":1200.0}` | `{"id":"c-3","banco":"Inter","saldo":1200.0}` | `201`, `400` |
| `POST` | `/contas/{id}/lancamentos` | Realizar crédito (`ENTRADA`) ou débito (`SAIDA`) | `{"descricao":"Supermercado","valor":150.0,"tipo":"SAIDA"}` | `{"id":"uuid","contaId":"c-1","descricao":"Supermercado","valor":150.0,"tipo":"SAIDA"}` | `201`, `400`, `404`, `422` |
| `GET` | `/contas/{id}/extrato` | Consultar extrato de lançamentos | `id` na URL | `[{"descricao":"Salario","valor":2000.0,"tipo":"ENTRADA"}]` | `200`, `404` |

---

### 3.2. Budget Service (Porta 8082)

| Método | Endpoint | Finalidade | Parâmetros / Body | Exemplo de Resposta | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/metas` | Listar todas as metas | Nenhum | `[{"categoria":"ALIMENTACAO","valorLimite":500.0,"valorGasto":0.0,"estourada":false}]` | `200` |
| `GET` | `/metas/{categoria}` | Buscar meta por categoria | `categoria` na URL | `{"categoria":"LAZER","valorLimite":200.0,"valorGasto":0.0}` | `200`, `404` |
| `POST` | `/metas` | Definir ou atualizar meta | `{"categoria":"SAUDE","valorLimite":400.0}` | `{"categoria":"SAUDE","valorLimite":400.0,"valorGasto":0.0}` | `201`, `400` |
| `POST` | `/metas/{categoria}/gastos` | Acumular gasto na meta | `{"valor":120.0}` | `{"categoria":"LAZER","valorLimite":200.0,"valorGasto":120.0,"estourada":false,"percentualConsumido":60.0}` | `200`, `400`, `404` |
| `GET` | `/metas/alertas` | Listar metas com teto estourado | Nenhum | `[{"categoria":"LAZER","valorLimite":200.0,"valorGasto":250.0,"estourada":true}]` | `200` |

---

### 3.3. Subscription Service (Porta 8083)

| Método | Endpoint | Finalidade | Parâmetros / Body | Exemplo de Resposta | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/assinaturas` | Listar todas as assinaturas | Nenhum | `[{"id":"sub-1","nome":"Netflix","valorMensal":55.9,"ativa":true,"contaDebitoId":"c-1"}]` | `200` |
| `POST` | `/assinaturas` | Cadastrar assinatura | `{"nome":"Max","valorMensal":39.9,"contaDebitoId":"c-1"}` | `{"id":"uuid","nome":"Max","valorMensal":39.9,"ativa":true}` | `201`, `400` |
| `GET` | `/assinaturas/total-mensal` | Somar custo fixo mensal | Nenhum | `{"totalMensal":100.70}` | `200` |
| `PUT` | `/assinaturas/{id}/status` | Ativar ou pausar assinatura | `{"ativa":false}` | `{"id":"sub-1","ativa":false}` | `200`, `404` |
| `POST` | `/assinaturas/{id}/processar-cobranca` | **Comunicação REST:** Dispara débito no `Account Service` | `id` na URL | `{"status":"SUCESSO","mensagem":"Cobranca processada...","detalhesDebito":{...}}` | `200`, `404`, `422`, `503` |

---

## 4. Tabela de Testes Unitários Implementados (Parte 6.5)

Foram implementados **17 casos de teste unitários** cobrindo regras de negócio, validações, casos felizes e tratamento de exceções:

| Microsserviço | Funcionalidade | Cenário Testado | Resultado Esperado | Status |
| :--- | :--- | :--- | :--- | :--- |
| **Contas** | Criar conta | Dados válidos | Conta criada com saldo inicial correto | **Aprovado** |
| **Contas** | Criar conta | Saldo inicial negativo | `IllegalArgumentException` lançada | **Aprovado** |
| **Contas** | Depósito (Crédito) | Valor positivo | Saldo acrescido e lançamento de ENTRADA | **Aprovado** |
| **Contas** | Saque (Débito) | Saldo suficiente | Saldo deduzido e lançamento de SAIDA | **Aprovado** |
| **Contas** | Saque (Débito) | Saldo insuficiente | `IllegalStateException` lançada | **Aprovado** |
| **Contas** | Operação | Conta inexistente | `NoSuchElementException` lançada | **Aprovado** |
| **Metas** | Definir meta | Dados válidos | Meta registrada com sucesso | **Aprovado** |
| **Metas** | Definir meta | Valor limite $\le 0$ | `IllegalArgumentException` lançada | **Aprovado** |
| **Metas** | Registrar gasto | Gasto dentro do limite | Gasto acumulado e status normal | **Aprovado** |
| **Metas** | Registrar gasto | Gasto superior ao limite | Alerta de estouro ativado (`estourada=true`) | **Aprovado** |
| **Metas** | Registrar gasto | Categoria inexistente | `NoSuchElementException` lançada | **Aprovado** |
| **Assinaturas** | Cadastrar assinatura | Dados válidos e conta informada | Assinatura criada com status ativo | **Aprovado** |
| **Assinaturas** | Total mensal | Múltiplas assinaturas com pausas | Total recalculado apenas com ativas | **Aprovado** |
| **Assinaturas** | Processar cobrança | Assinatura ativa com mock REST | Comunicação REST disparada e aprovada | **Aprovado** |
| **Assinaturas** | Processar cobrança | Assinatura inativa/pausada | `IllegalStateException` impedindo cobrança | **Aprovado** |
| **Assinaturas** | Processar cobrança | Falha no serviço de contas (timeout/503) | `IOException` capturada e tratada | **Aprovado** |
| **Assinaturas** | Processar cobrança | Assinatura inexistente | `NoSuchElementException` lançada | **Aprovado** |

---

## 5. Instruções de Execução Passo a Passo (Parte 6.6)

### 5.1. Pré-requisitos
- **Java SE 17+** (testado e compatível com Java 21 e 22).

### 5.2. Executar os Testes Unitários Automatizados
Basta executar o runner JUnit incluído no projeto:
```cmd
java -jar microservices\lib\junit-platform-console-standalone.jar execute --class-path "microservices\account-service\bin;microservices\budget-service\bin;microservices\subscription-service\bin" --scan-class-path
```

### 5.3. Inicializar os Três Microsserviços
Cada microsserviço é independente e pode ser iniciado em terminais separados:

**Terminal 1 — Account Service (Porta 8081):**
```cmd
java -cp microservices\account-service\bin com.engsoft.account.AccountHttpServer
```

**Terminal 2 — Budget Service (Porta 8082):**
```cmd
java -cp microservices\budget-service\bin com.engsoft.budget.BudgetHttpServer
```

**Terminal 3 — Subscription Service (Porta 8083):**
```cmd
java -cp microservices\subscription-service\bin com.engsoft.subscription.SubscriptionHttpServer
```

### 5.4. Executar os Testes de API e Comunicação Inter-serviços
Com os serviços rodando, você pode executar o script automatizado de testes de API e integração:
```powershell
powershell -ExecutionPolicy Bypass -File .\executar_evidencias.ps1
```

Ou executar requisições manuais via `curl`:
```bash
# 1. Consultar Contas
curl http://localhost:8081/contas

# 2. Consultar Metas
curl http://localhost:8082/metas

# 3. Testar Comunicação REST (Cobrança da assinatura sub-1 na conta c-1)
curl -X POST http://localhost:8083/assinaturas/sub-1/processar-cobranca

# 4. Verificar extrato gerado automaticamente no Account Service
curl http://localhost:8081/contas/c-1/extrato
```
