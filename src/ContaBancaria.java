import java.util.ArrayList;

public class ContaBancaria {
    private String banco;
    private String agencia;
    private String numeroConta;
    private double saldo;
    private ArrayList<Lancamento> lancamentos;

    public ContaBancaria(String banco, String agencia, String numeroConta, double saldo) {
        this.banco = banco;
        this.agencia = agencia;
        this.numeroConta = numeroConta;
        this.saldo = saldo;
        this.lancamentos = new ArrayList<>();
    }

    // ATENÇÃO: Verifique se a palavra PUBLIC está aqui na frente!
    public void exibirConta() {
        System.out.println("Banco: " + banco + " | Agencia: " + agencia
                + " | Conta: " + numeroConta + " | Saldo: R$ " + saldo);
    }

    public void registrarLancamento(String descricao, double valor, TipoLancamento tipo) {
        Lancamento novo = new Lancamento(descricao, valor, tipo);
        lancamentos.add(novo);
        if (tipo == TipoLancamento.ENTRADA) {
            saldo = saldo + valor;
        } else {
            saldo = saldo - valor;
        }
    }

    public void exibirExtrato() {
        System.out.println("\nExtrato da conta " + numeroConta + " (" + banco + ")");
        if (lancamentos.size() == 0) {
            System.out.println("Nenhum lancamento registrado.");
            return;
        }
        for (int i = 0; i < lancamentos.size(); i++) {
            System.out.println("- " + lancamentos.get(i).getDescricao() + " | R$ " + lancamentos.get(i).getValor());
        }
    }

    public String getBanco() { return banco; }
    public String getAgencia() { return agencia; }
    public String getNumeroConta() { return numeroConta; }
    public double getSaldo() { return saldo; }
    public ArrayList<Lancamento> getLancamentos() { return lancamentos; }
}