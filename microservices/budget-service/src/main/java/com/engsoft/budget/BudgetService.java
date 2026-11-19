package com.engsoft.budget;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BudgetService {
    private final Map<String, Meta> metasPorCategoria = new ConcurrentHashMap<>();

    public BudgetService() {
        // Carga inicial
        definirMeta("ALIMENTACAO", 500.0);
        definirMeta("LAZER", 200.0);
        definirMeta("TRANSPORTE", 350.0);
    }

    public synchronized Meta definirMeta(String categoria, double valorLimite) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria e obrigatoria.");
        }
        if (valorLimite <= 0) {
            throw new IllegalArgumentException("Valor limite deve ser maior que zero.");
        }
        String chave = categoria.trim().toUpperCase();
        Meta meta = new Meta(chave, valorLimite);
        metasPorCategoria.put(chave, meta);
        return meta;
    }

    public Meta buscarMeta(String categoria) {
        if (categoria == null) return null;
        return metasPorCategoria.get(categoria.trim().toUpperCase());
    }

    public Collection<Meta> listarMetas() {
        return metasPorCategoria.values();
    }

    public synchronized Meta registrarGasto(String categoria, double valor) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria e obrigatoria.");
        }
        String chave = categoria.trim().toUpperCase();
        Meta meta = metasPorCategoria.get(chave);
        if (meta == null) {
            throw new NoSuchElementException("Meta nao encontrada para a categoria: " + chave);
        }
        meta.registrarGasto(valor);
        return meta;
    }

    public List<Meta> listarMetasEstouradas() {
        List<Meta> estouradas = new ArrayList<>();
        for (Meta m : metasPorCategoria.values()) {
            if (m.isEstourada()) {
                estouradas.add(m);
            }
        }
        return estouradas;
    }
}
