package com.engsoft.subscription;

import java.io.IOException;

public interface AccountClient {
    /**
     * Envia uma requisicao HTTP POST para o Account Service registrando o debito do valor da assinatura.
     * Retorna a resposta JSON recebida.
     * Lanca IOException se houver erro de conexao ou status de erro HTTP.
     */
    String registrarDebito(String contaId, String descricao, double valor) throws IOException, InterruptedException;
}
