package com.engsoft.budget;

public class Meta {
    private String categoria;
    private double valorLimite;
    private double valorGasto;

    public Meta(String categoria, double valorLimite) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria nao pode ser nula ou vazia.");
        }
        if (valorLimite <= 0) {
            throw new IllegalArgumentException("Valor limite da meta deve ser maior que zero.");
        }
        this.categoria = categoria.trim().toUpperCase();
        this.valorLimite = valorLimite;
        this.valorGasto = 0.0;
    }

    public String getCategoria() { return categoria; }
    public double getValorLimite() { return valorLimite; }
    public double getValorGasto() { return valorGasto; }

    public void registrarGasto(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor do gasto deve ser maior que zero.");
        }
        this.valorGasto += valor;
    }

    public boolean isEstourada() {
        return this.valorGasto > this.valorLimite;
    }

    public double getPercentualConsumido() {
        return (valorLimite > 0) ? (valorGasto / valorLimite) * 100.0 : 0.0;
    }

    public String toJson() {
        return "{\"categoria\":\"" + categoria + "\",\"valorLimite\":" + valorLimite +
               ",\"valorGasto\":" + valorGasto + ",\"estourada\":" + isEstourada() +
               ",\"percentualConsumido\":" + String.format(java.util.Locale.US, "%.2f", getPercentualConsumido()) + "}";
    }
}
