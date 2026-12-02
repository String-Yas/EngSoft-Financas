import java.util.ArrayList;

public class GerenciadorContas {

    private ArrayList<ContaBancaria> contas;

    public GerenciadorContas() {
        this.contas = new ArrayList<>();
    }

    public void cadastrarConta(String banco, String agencia, String numeroConta, double saldo) {
        ContaBancaria nova = new ContaBancaria(banco, agencia, numeroConta, saldo);
        contas.add(nova);
        System.out.println("Conta cadastrada com sucesso!");
    }

    public void listarContas() {
        System.out.println("\nContas cadastradas");

        if (contas.size() == 0) {
            System.out.println("Nenhuma conta cadastrada.");
            return;
        }

        for (int i = 0; i < contas.size(); i++) {
            System.out.print((i + 1) + ". ");
            contas.get(i).exibirConta();
        }
    }

    public int getQuantidadeContas() {
        return contas.size();
    }

    public ContaBancaria getConta(int indice) {
        if (indice < 0 || indice >= contas.size()) {
            return null;
        }
        return contas.get(indice);
    }
}
