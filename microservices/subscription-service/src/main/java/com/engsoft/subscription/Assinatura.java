package com.engsoft.subscription;

public class Assinatura {
    private String id;
    private String nome;
    private double valorMensal;
    private boolean ativa;
    private String contaDebitoId;

    public Assinatura(String id, String nome, double valorMensal, String contaDebitoId) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome da assinatura e obrigatorio.");
        }
        if (valorMensal <= 0) {
            throw new IllegalArgumentException("Valor mensal deve ser maior que zero.");
        }
        if (contaDebitoId == null || contaDebitoId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID da conta para debito e obrigatorio.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.valorMensal = valorMensal;
        this.ativa = true;
        this.contaDebitoId = contaDebitoId.trim();
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public double getValorMensal() { return valorMensal; }
    public boolean isAtiva() { return ativa; }
    public String getContaDebitoId() { return contaDebitoId; }

    public void setAtiva(boolean ativa) { this.ativa = ativa; }

    public String toJson() {
        return "{\"id\":\"" + escape(id) + "\",\"nome\":\"" + escape(nome) +
               "\",\"valorMensal\":" + valorMensal + ",\"ativa\":" + ativa +
               ",\"contaDebitoId\":\"" + escape(contaDebitoId) + "\"}";
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }
}
