package com.engsoft.account;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AccountService {
    private final Map<String, ContaBancaria> contas = new ConcurrentHashMap<>();
    private final Map<String, List<Lancamento>> extratos = new ConcurrentHashMap<>();

    public AccountService() {
        // Carga inicial para testes
        criarConta("c-1", "Itau Unibanco", "0430", "12345-6", 3500.00);
        criarConta("c-2", "Nubank", "0001", "98765-4", 650.00);
    }

    public synchronized ContaBancaria criarConta(String id, String banco, String agencia, String numeroConta, double saldoInicial) {
        if (banco == null || banco.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do banco e obrigatorio.");
        }
        if (agencia == null || agencia.trim().isEmpty() || numeroConta == null || numeroConta.trim().isEmpty()) {
            throw new IllegalArgumentException("Agencia e numero da conta sao obrigatorios.");
        }
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("Saldo inicial nao pode ser negativo.");
        }
        String contaId = (id != null && !id.trim().isEmpty()) ? id : UUID.randomUUID().toString();
        ContaBancaria nova = new ContaBancaria(contaId, banco, agencia, numeroConta, saldoInicial);
        contas.put(contaId, nova);
        extratos.put(contaId, new ArrayList<>());
        return nova;
    }

    public ContaBancaria buscarConta(String id) {
        return contas.get(id);
    }

    public Collection<ContaBancaria> listarContas() {
        return contas.values();
    }

    public synchronized Lancamento registrarLancamento(String contaId, String descricao, double valor, String tipo) {
        ContaBancaria conta = buscarConta(contaId);
        if (conta == null) {
            throw new NoSuchElementException("Conta com ID " + contaId + " nao encontrada.");
        }
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("Descricao do lancamento e obrigatoria.");
        }
        if (!"ENTRADA".equalsIgnoreCase(tipo) && !"SAIDA".equalsIgnoreCase(tipo)) {
            throw new IllegalArgumentException("Tipo de lancamento invalido. Use ENTRADA ou SAIDA.");
        }

        if ("ENTRADA".equalsIgnoreCase(tipo)) {
            conta.creditar(valor);
        } else {
            conta.debitar(valor);
        }

        Lancamento lancamento = new Lancamento(UUID.randomUUID().toString(), contaId, descricao, valor, tipo.toUpperCase());
        extratos.computeIfAbsent(contaId, k -> new ArrayList<>()).add(lancamento);
        return lancamento;
    }

    public List<Lancamento> consultarExtrato(String contaId) {
        ContaBancaria conta = buscarConta(contaId);
        if (conta == null) {
            throw new NoSuchElementException("Conta com ID " + contaId + " nao encontrada.");
        }
        return extratos.getOrDefault(contaId, Collections.emptyList());
    }
}
