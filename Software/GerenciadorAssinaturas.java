import java.util.ArrayList;

public class GerenciadorAssinaturas {

    private ArrayList<Assinatura> assinaturas;

    public GerenciadorAssinaturas() {
        this.assinaturas = new ArrayList<>();
    }

    public void cadastrarAssinatura(String nome, double valorMensal) {
        Assinatura nova = new Assinatura(nome, valorMensal);
        assinaturas.add(nova);
        System.out.println("Assinatura " + nome + " cadastrada com sucesso!");
    }

    public void listarAssinaturas() {
        System.out.println("\nAssinaturas cadastradas");

        if (assinaturas.size() == 0) {
            System.out.println("Nenhuma assinatura cadastrada.");
            return;
        }

        for (int i = 0; i < assinaturas.size(); i++) {
            System.out.print((i + 1) + ". ");
            assinaturas.get(i).exibir();
        }
    }

    public void cancelarAssinatura(int indice) {
        if (indice < 0 || indice >= assinaturas.size()) {
            System.out.println("Assinatura invalida!");
            return;
        }

        Assinatura a = assinaturas.get(indice);

        if (!a.isAtiva()) {
            System.out.println("Essa assinatura ja esta cancelada.");
            return;
        }

        a.cancelar();
        System.out.println("Assinatura " + a.getNome() + " cancelada.");
    }

    public void exibirTotalMensal() {
        double total = 0;

        for (int i = 0; i < assinaturas.size(); i++) {
            Assinatura a = assinaturas.get(i);
            if (a.isAtiva()) {
                total = total + a.getValorMensal();
            }
        }

        total = (int)(total * 100);
        total = total / 100;

        System.out.println("\nTotal mensal de assinaturas ativas: R$ " + total);
    }

    public int getQuantidadeAssinaturas() {
        return assinaturas.size();
    }
}
