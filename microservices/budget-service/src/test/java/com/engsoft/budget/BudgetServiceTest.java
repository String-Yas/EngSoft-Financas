package com.engsoft.budget;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class BudgetServiceTest {

    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        budgetService = new BudgetService();
    }

    @Test
    @DisplayName("Deve definir uma nova meta de orcamento com sucesso")
    void deveDefinirMetaComSucesso() {
        Meta meta = budgetService.definirMeta("EDUCACAO", 800.0);

        assertNotNull(meta);
        assertEquals("EDUCACAO", meta.getCategoria());
        assertEquals(800.0, meta.getValorLimite(), 0.001);
        assertEquals(0.0, meta.getValorGasto(), 0.001);
        assertFalse(meta.isEstourada());
    }

    @Test
    @DisplayName("Deve rejeitar definicao de meta com valor limite menor ou igual a zero")
    void deveRejeitarMetaComLimiteInvalido() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            budgetService.definirMeta("SAUDE", 0.0);
        });
        assertEquals("Valor limite deve ser maior que zero.", ex.getMessage());
    }

    @Test
    @DisplayName("Deve registrar gasto acumulado dentro do limite estabelecido")
    void deveRegistrarGastoDentroDoLimite() {
        // Meta de ALIMENTACAO inicializada com 500.0
        Meta meta = budgetService.registrarGasto("ALIMENTACAO", 200.0);

        assertEquals(200.0, meta.getValorGasto(), 0.001);
        assertFalse(meta.isEstourada());
        assertEquals(40.0, meta.getPercentualConsumido(), 0.01);
    }

    @Test
    @DisplayName("Deve detectar estouro de orcamento quando gasto ultrapassa o limite")
    void deveDetectarEstouroDeOrcamento() {
        // Meta de LAZER inicializada com 200.0
        Meta meta = budgetService.registrarGasto("LAZER", 250.0);

        assertEquals(250.0, meta.getValorGasto(), 0.001);
        assertTrue(meta.isEstourada());
        assertEquals(125.0, meta.getPercentualConsumido(), 0.01);

        List<Meta> estouradas = budgetService.listarMetasEstouradas();
        assertTrue(estouradas.stream().anyMatch(m -> m.getCategoria().equals("LAZER")));
    }

    @Test
    @DisplayName("Deve lancar excecao ao tentar registrar gasto em categoria inexistente")
    void deveRejeitarGastoCategoriaInexistente() {
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> {
            budgetService.registrarGasto("VIAGENS", 100.0);
        });
        assertTrue(ex.getMessage().contains("Meta nao encontrada"));
    }
}
