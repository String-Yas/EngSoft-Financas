# RELATÓRIO DE EVIDÊNCIAS DE TESTES — SPRINT 07
**Projeto:** Sistema Integrado de Gestão Financeira Pessoal em Microsserviços  
**Data de Execução:** 18/11/2026  
**Resultado Geral:** APROVADO COM 100% DE SUCESSO

---

## 1. Evidências dos Testes Unitários Automatizados (Parte III)

### 1.1. Resumo da Execução JUnit 5
A execução foi realizada através do JUnit Platform Console Runner (`junit-platform-console-standalone-1.10.2.jar`), escaneando os três módulos de microsserviços.

```text
Thanks for using JUnit! Support its development at https://junit.org/sponsoring

.
+-- JUnit Jupiter [OK]
| +-- AccountServiceTest [OK]
| | +-- Deve realizar saque (debito) com sucesso quando ha saldo suficiente [OK]
| | +-- Deve realizar deposito (credito) com sucesso e atualizar o saldo [OK]
| | +-- Deve criar uma nova conta bancaria com sucesso [OK]
| | +-- Deve rejeitar criacao de conta com saldo inicial negativo [OK]
| | +-- Deve rejeitar saque quando o saldo for insuficiente [OK]
| | '-- Deve rejeitar operacao para conta inexistente [OK]
| +-- BudgetServiceTest [OK]
| | +-- Deve rejeitar definicao de meta com valor limite menor ou igual a zero [OK]
| | +-- Deve detectar estouro de orcamento quando gasto ultrapassa o limite [OK]
| | +-- Deve lancar excecao ao tentar registrar gasto em categoria inexistente [OK]
| | +-- Deve definir uma nova meta de orcamento com sucesso [OK]
| | '-- Deve registrar gasto acumulado dentro do limite estabelecido [OK]
| '-- SubscriptionServiceTest [OK]
|   +-- Deve tratar adequadamente falha na integracao REST com o servico de contas [OK]
|   +-- Deve impedir cobranca de assinatura cancelada ou inativa [OK]
|   +-- Deve calcular corretamente o gasto total mensal de assinaturas ativas [OK]
|   +-- Deve cadastrar uma nova assinatura com sucesso [OK]
|   +-- Deve rejeitar cobranca para assinatura inexistente [OK]
|   '-- Deve processar cobranca com sucesso comunicando via REST com AccountService [OK]
+-- JUnit Vintage [OK]
'-- JUnit Platform Suite [OK]

Test run finished after 318 ms
[         6 containers found      ]
[         0 containers skipped    ]
[         6 containers started    ]
[         0 containers aborted    ]
[         6 containers successful ]
[         0 containers failed     ]
[        17 tests found           ]
[         0 tests skipped         ]
[        17 tests started         ]
[         0 tests aborted         ]
[        17 tests successful      ]
[         0 tests failed          ]
```

---

## 2. Evidências dos Testes das APIs REST e Integração (Parte IV)

Os três microsserviços foram inicializados de forma independente:
- `Account Service`: porta `8081`
- `Budget Service`: porta `8082`
- `Subscription Service`: porta `8083`

Abaixo estão registrados os testes das APIs com as respectivas requisições e respostas JSON.

---

### Evidência 1: Consulta Realizada com Sucesso (GET)
- **Operação:** `GET http://localhost:8081/contas`
- **Código HTTP:** `200 OK`
- **Resposta JSON:**
```json
[
  {
    "id": "c-1",
    "banco": "Itau Unibanco",
    "agencia": "0430",
    "numeroConta": "12345-6",
    "saldo": 3444.1
  },
  {
    "id": "c-2",
    "banco": "Nubank",
    "agencia": "0001",
    "numeroConta": "98765-4",
    "saldo": 650.0
  }
]
```

---

### Evidência 2: Cadastro Realizado com Sucesso (POST)
- **Operação:** `POST http://localhost:8081/contas`
- **Código HTTP:** `201 Created`
- **Payload Enviado:**
```json
{
  "id": "c-3",
  "banco": "Banco Inter",
  "agencia": "0001",
  "numeroConta": "55555-5",
  "saldo": 1200.0
}
```
- **Resposta JSON:**
```json
{
  "id": "c-3",
  "banco": "Banco Inter",
  "agencia": "0001",
  "numeroConta": "55555-5",
  "saldo": 1200.0
}
```

---

### Evidência 3: Alteração de Gasto e Regra de Negócio (POST)
- **Operação:** `POST http://localhost:8082/metas/LAZER/gastos`
- **Código HTTP:** `200 OK`
- **Payload Enviado:**
```json
{
  "valor": 250.0
}
```
- **Resposta JSON:**
```json
{
  "categoria": "LAZER",
  "valorLimite": 200.0,
  "valorGasto": 250.0,
  "estourada": true,
  "percentualConsumido": 125.00
}
```

---

### Evidência 4: Consulta de Alertas de Teto Orçamentário (GET)
- **Operação:** `GET http://localhost:8082/metas/alertas`
- **Código HTTP:** `200 OK`
- **Resposta JSON:**
```json
[
  {
    "categoria": "LAZER",
    "valorLimite": 200.0,
    "valorGasto": 250.0,
    "estourada": true,
    "percentualConsumido": 125.00
  }
]
```

---

### Evidência 5: Operação Envolvendo Comunicação REST Entre Dois Microsserviços
- **Origem:** `Subscription Service` (Porta 8083)
- **Destino:** `Account Service` (Porta 8081)
- **Operação Chamada pelo Cliente:** `POST http://localhost:8083/assinaturas/sub-2/processar-cobranca`
- **Ação Interna Inter-serviços:** O `Subscription Service` disparou internamente um `POST http://localhost:8081/contas/c-1/lancamentos` contendo débito de R$ 24,90 referente ao Spotify.
- **Código HTTP:** `200 OK`
- **Resposta JSON Retornada:**
```json
{
  "status": "SUCESSO",
  "mensagem": "Cobranca processada com sucesso no Account Service",
  "detalhesDebito": {
    "id": "583ef988-5740-483e-8f78-8f06783720b3",
    "contaId": "c-1",
    "descricao": "Debito Assinatura: Spotify",
    "valor": 24.9,
    "tipo": "SAIDA",
    "dataHora": "2026-11-18 23:04:13"
  }
}
```

---

### Evidência 6: Comprovação do Débito no Extrato do Account Service
- **Operação:** `GET http://localhost:8081/contas/c-1/extrato`
- **Código HTTP:** `200 OK`
- **Resposta JSON:**
```json
[
  {
    "id": "4cb7ced2-3e8b-4d50-b4fc-6cb65f688316",
    "contaId": "c-1",
    "descricao": "Debito Assinatura: Netflix",
    "valor": 55.9,
    "tipo": "SAIDA",
    "dataHora": "2026-11-18 22:57:23"
  },
  {
    "id": "583ef988-5740-483e-8f78-8f06783720b3",
    "contaId": "c-1",
    "descricao": "Debito Assinatura: Spotify",
    "valor": 24.9,
    "tipo": "SAIDA",
    "dataHora": "2026-11-18 23:04:13"
  }
]
```

---

### Evidência 7: Requisição com Erro de Negócio (Saldo Insuficiente)
- **Operação:** `POST http://localhost:8081/contas/c-1/lancamentos`
- **Código HTTP:** `422 Unprocessable Entity`
- **Payload Enviado:**
```json
{
  "descricao": "Compra Excessiva",
  "valor": 99999.0,
  "tipo": "SAIDA"
}
```
- **Resposta:** Rejeição controlada com código HTTP 422 impedindo saldo negativo.

---

### Evidência 8: Requisição Inválida / Recurso Inexistente
- **Operação:** `GET http://localhost:8082/metas/CATEGORIA_INEXISTENTE`
- **Código HTTP:** `404 Not Found`
- **Resposta:** Rejeição controlada com código HTTP 404 informando recurso inexistente.
