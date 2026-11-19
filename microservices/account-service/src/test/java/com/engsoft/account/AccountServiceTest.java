package com.engsoft.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class AccountServiceTest {

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
    }

    @Test
    @DisplayName("Deve criar uma nova conta bancaria com sucesso")
    void deveCriarContaComSucesso() {
        ContaBancaria conta = accountService.criarConta("c-teste", "Banco do Brasil", "1234", "99999-0", 1000.0);

        assertNotNull(conta);
        assertEquals("c-teste", conta.getId());
        assertEquals("Banco do Brasil", conta.getBanco());
        assertEquals(1000.0, conta.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("Deve rejeitar criacao de conta com saldo inicial negativo")
    void deveRejeitarContaComSaldoNegativo() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            accountService.criarConta("c-invalida", "Bradesco", "0001", "11111-2", -50.0);
        });
        assertEquals("Saldo inicial nao pode ser negativo.", ex.getMessage());
    }

    @Test
    @DisplayName("Deve realizar deposito (credito) com sucesso e atualizar o saldo")
    void deveRealizarDepositoComSucesso() {
        Lancamento lancamento = accountService.registrarLancamento("c-1", "Salario mensal", 2000.0, "ENTRADA");

        assertNotNull(lancamento);
        assertEquals("ENTRADA", lancamento.getTipo());
        assertEquals(2000.0, lancamento.getValor(), 0.001);

        ContaBancaria conta = accountService.buscarConta("c-1");
        assertEquals(5500.0, conta.getSaldo(), 0.001); // 3500 + 2000
    }

    @Test
    @DisplayName("Deve realizar saque (debito) com sucesso quando ha saldo suficiente")
    void deveRealizarSaqueComSucesso() {
        Lancamento lancamento = accountService.registrarLancamento("c-2", "Supermercado", 150.0, "SAIDA");

        assertNotNull(lancamento);
        assertEquals("SAIDA", lancamento.getTipo());
        assertEquals(150.0, lancamento.getValor(), 0.001);

        ContaBancaria conta = accountService.buscarConta("c-2");
        assertEquals(500.0, conta.getSaldo(), 0.001); // 650 - 150
    }

    @Test
    @DisplayName("Deve rejeitar saque quando o saldo for insuficiente")
    void deveRejeitarSaqueSaldoInsuficiente() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            accountService.registrarLancamento("c-2", "Compra de Luxo", 10000.0, "SAIDA");
        });
        assertTrue(ex.getMessage().contains("Saldo insuficiente"));
    }

    @Test
    @DisplayName("Deve rejeitar operacao para conta inexistente")
    void deveRejeitarOperacaoContaInexistente() {
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> {
            accountService.registrarLancamento("c-inexistente", "Teste", 50.0, "ENTRADA");
        });
        assertTrue(ex.getMessage().contains("nao encontrada"));
    }
}
