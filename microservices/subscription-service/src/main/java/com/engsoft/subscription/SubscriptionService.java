package com.engsoft.subscription;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SubscriptionService {
    private final Map<String, Assinatura> assinaturas = new ConcurrentHashMap<>();
    private final AccountClient accountClient;

    public SubscriptionService(AccountClient accountClient) {
        this.accountClient = accountClient;
        // Carga inicial
        cadastrarAssinatura("sub-1", "Netflix", 55.90, "c-1");
        cadastrarAssinatura("sub-2", "Spotify", 24.90, "c-1");
        cadastrarAssinatura("sub-3", "Amazon Prime", 19.90, "c-2");
    }

    public synchronized Assinatura cadastrarAssinatura(String id, String nome, double valorMensal, String contaDebitoId) {
        String subId = (id != null && !id.trim().isEmpty()) ? id : UUID.randomUUID().toString();
        Assinatura assinatura = new Assinatura(subId, nome, valorMensal, contaDebitoId);
        assinaturas.put(subId, assinatura);
        return assinatura;
    }

    public Assinatura buscarAssinatura(String id) {
        return assinaturas.get(id);
    }

    public Collection<Assinatura> listarAssinaturas() {
        return assinaturas.values();
    }

    public double calcularGastoTotalMensal() {
        double total = 0.0;
        for (Assinatura a : assinaturas.values()) {
            if (a.isAtiva()) {
                total += a.getValorMensal();
            }
        }
        return total;
    }

    public synchronized Assinatura alternarStatus(String id, boolean ativa) {
        Assinatura a = assinaturas.get(id);
        if (a == null) {
            throw new NoSuchElementException("Assinatura com ID " + id + " nao encontrada.");
        }
        a.setAtiva(ativa);
        return a;
    }

    /**
     * Regra de negócio com integração REST:
     * Dispara o débito da mensalidade na conta bancária vinculada através do Account Service.
     */
    public synchronized String processarCobranca(String id) throws IOException, InterruptedException {
        Assinatura a = assinaturas.get(id);
        if (a == null) {
            throw new NoSuchElementException("Assinatura com ID " + id + " nao encontrada.");
        }
        if (!a.isAtiva()) {
            throw new IllegalStateException("Nao e possivel cobrar uma assinatura inativa/cancelada.");
        }

        String descricao = "Debito Assinatura: " + a.getNome();
        // Chama a API REST do Account Service
        String resultadoDebito = accountClient.registrarDebito(a.getContaDebitoId(), descricao, a.getValorMensal());
        return "{\"status\":\"SUCESSO\",\"mensagem\":\"Cobranca processada com sucesso no Account Service\",\"detalhesDebito\":" + resultadoDebito + "}";
    }
}
