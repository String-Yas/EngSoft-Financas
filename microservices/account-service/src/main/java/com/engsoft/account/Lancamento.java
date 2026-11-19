package com.engsoft.account;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Lancamento {
    private String id;
    private String contaId;
    private String descricao;
    private double valor;
    private String tipo; // "ENTRADA" ou "SAIDA"
    private String dataHora;

    public Lancamento(String id, String contaId, String descricao, double valor, String tipo) {
        this.id = id;
        this.contaId = contaId;
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
        this.dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getId() { return id; }
    public String getContaId() { return contaId; }
    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }
    public String getTipo() { return tipo; }
    public String getDataHora() { return dataHora; }

    public String toJson() {
        return "{\"id\":\"" + escape(id) + "\",\"contaId\":\"" + escape(contaId) + "\",\"descricao\":\"" + escape(descricao) +
               "\",\"valor\":" + valor + ",\"tipo\":\"" + escape(tipo) + "\",\"dataHora\":\"" + escape(dataHora) + "\"}";
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }
}
