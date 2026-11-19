package com.engsoft.subscription;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class SubscriptionServiceTest {

    private SubscriptionService subscriptionService;
    private MockAccountClient mockAccountClient;

    // Mock isolado do cliente REST para simular respostas e falhas do servico externo (Requisito 4.3)
    private static class MockAccountClient implements AccountClient {
        boolean deveFalhar = false;
        String ultimoContaId;
        String ultimaDescricao;
        double ultimoValor;

        @Override
        public String registrarDebito(String contaId, String descricao, double valor) throws IOException {
            if (deveFalhar) {
                throw new IOException("Falha de conexao simulada com o servico de contas.");
            }
            this.ultimoContaId = contaId;
            this.ultimaDescricao = descricao;
            this.ultimoValor = valor;
            return "{\"id\":\"mock-lancamento-123\",\"status\":\"DEBITADO\"}";
        }
    }

    @BeforeEach
    void setUp() {
        mockAccountClient = new MockAccountClient();
        subscriptionService = new SubscriptionService(mockAccountClient);
    }

    @Test
    @DisplayName("Deve cadastrar uma nova assinatura com sucesso")
    void deveCadastrarAssinaturaComSucesso() {
        Assinatura sub = subscriptionService.cadastrarAssinatura("sub-teste", "YouTube Premium", 34.90, "c-1");

        assertNotNull(sub);
        assertEquals("sub-teste", sub.getId());
        assertEquals("YouTube Premium", sub.getNome());
        assertEquals(34.90, sub.getValorMensal(), 0.001);
        assertTrue(sub.isAtiva());
        assertEquals("c-1", sub.getContaDebitoId());
    }

    @Test
    @DisplayName("Deve calcular corretamente o gasto total mensal de assinaturas ativas")
    void deveCalcularGastoTotalMensal() {
        // Inicial: Netflix (55.90) + Spotify (24.90) + Amazon Prime (19.90) = 100.70
        double total = subscriptionService.calcularGastoTotalMensal();
        assertEquals(100.70, total, 0.01);

        // Desativa Spotify
        subscriptionService.alternarStatus("sub-2", false);

        // Novo total: 100.70 - 24.90 = 75.80
        double totalAposPausar = subscriptionService.calcularGastoTotalMensal();
        assertEquals(75.80, totalAposPausar, 0.01);
    }

    @Test
    @DisplayName("Deve processar cobranca com sucesso comunicando via REST com AccountService")
    void deveProcessarCobrancaComSucesso() throws Exception {
        String resultado = subscriptionService.processarCobranca("sub-1");

        assertNotNull(resultado);
        assertTrue(resultado.contains("SUCESSO"));
        assertEquals("c-1", mockAccountClient.ultimoContaId);
        assertEquals(55.90, mockAccountClient.ultimoValor, 0.001);
        assertEquals("Debito Assinatura: Netflix", mockAccountClient.ultimaDescricao);
    }

    @Test
    @DisplayName("Deve impedir cobranca de assinatura cancelada ou inativa")
    void deveRejeitarCobrancaAssinaturaInativa() {
        subscriptionService.alternarStatus("sub-1", false);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            subscriptionService.processarCobranca("sub-1");
        });
        assertTrue(ex.getMessage().contains("Nao e possivel cobrar uma assinatura inativa"));
    }

    @Test
    @DisplayName("Deve tratar adequadamente falha na integracao REST com o servico de contas")
    void deveTratarFalhaNaComunicacaoRest() {
        mockAccountClient.deveFalhar = true;

        IOException ex = assertThrows(IOException.class, () -> {
            subscriptionService.processarCobranca("sub-1");
        });
        assertTrue(ex.getMessage().contains("Falha de conexao"));
    }

    @Test
    @DisplayName("Deve rejeitar cobranca para assinatura inexistente")
    void deveRejeitarCobrancaAssinaturaInexistente() {
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> {
            subscriptionService.processarCobranca("sub-inexistente");
        });
        assertTrue(ex.getMessage().contains("nao encontrada"));
    }
}
