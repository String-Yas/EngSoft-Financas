package com.engsoft.account;

public class ContaBancaria {
    private String id;
    private String banco;
    private String agencia;
    private String numeroConta;
    private double saldo;

    public ContaBancaria(String id, String banco, String agencia, String numeroConta, double saldo) {
        this.id = id;
        this.banco = banco;
        this.agencia = agencia;
        this.numeroConta = numeroConta;
        this.saldo = saldo;
    }

    public String getId() { return id; }
    public String getBanco() { return banco; }
    public String getAgencia() { return agencia; }
    public String getNumeroConta() { return numeroConta; }
    public double getSaldo() { return saldo; }

    public void creditar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor de credito deve ser maior que zero.");
        }
        this.saldo += valor;
    }

    public void debitar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor de debito deve ser maior que zero.");
        }
        if (valor > this.saldo) {
            throw new IllegalStateException("Saldo insuficiente. Saldo atual: R$ " + this.saldo + ", Debito: R$ " + valor);
        }
        this.saldo -= valor;
    }

    public String toJson() {
        return "{\"id\":\"" + escape(id) + "\",\"banco\":\"" + escape(banco) + "\",\"agencia\":\"" + escape(agencia) +
               "\",\"numeroConta\":\"" + escape(numeroConta) + "\",\"saldo\":" + saldo + "}";
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }
}
