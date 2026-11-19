import java.util.ArrayList;

public class GerenciadorInvestimentos {

    private ArrayList<Investimento> investimentos;

    public GerenciadorInvestimentos() {
        this.investimentos = new ArrayList<>();
        carregarInvestimentosPadrao();
    }

    public void carregarInvestimentosPadrao() {
        investimentos.add(new Investimento("Poupanca", 0.5, PerfilInvestidor.CONSERVADOR));
        investimentos.add(new Investimento("Tesouro Selic", 0.9, PerfilInvestidor.CONSERVADOR));
        investimentos.add(new Investimento("CDB", 1.0, PerfilInvestidor.MODERADO));
        investimentos.add(new Investimento("Fundos Imobiliarios", 1.2, PerfilInvestidor.MODERADO));
        investimentos.add(new Investimento("Acoes", 1.8, PerfilInvestidor.ARROJADO));
        investimentos.add(new Investimento("Criptomoedas", 2.5, PerfilInvestidor.ARROJADO));
    }

    public void cadastrarInvestimento(String nome, double taxaMensal, PerfilInvestidor perfil) {
        Investimento novo = new Investimento(nome, taxaMensal, perfil);
        investimentos.add(novo);
        System.out.println("Investimento " + nome + " cadastrado com sucesso!");
    }

    public void listarInvestimentos() {
        System.out.println("\nInvestimentos disponiveis");

        if (investimentos.size() == 0) {
            System.out.println("Nenhum investimento cadastrado.");
            return;
        }

        for (int i = 0; i < investimentos.size(); i++) {
            investimentos.get(i).exibir();
        }
    }

    public int contarInvestimentosDoPerfil(PerfilInvestidor perfil) {
        int total = 0;
        for (int i = 0; i < investimentos.size(); i++) {
            if (investimentos.get(i).getPerfil() == perfil) {
                total = total + 1;
            }
        }
        return total;
    }

    public void gerarSugestao(PerfilInvestidor perfil, double valorTotal, int meses) {
        int quantidade = contarInvestimentosDoPerfil(perfil);

        if (quantidade == 0) {
            System.out.println("Nenhum investimento disponivel para o perfil " + perfil);
            return;
        }

        double percentual = 100.0 / quantidade;
        double valorPorInvestimento = valorTotal / quantidade;

        System.out.println("\nSugestao para perfil " + perfil);
        System.out.println("Valor total a investir: R$ " + valorTotal);
        System.out.println("Simulacao para: " + meses + " meses\n");

        double totalFinal = 0;

        for (int i = 0; i < investimentos.size(); i++) {
            Investimento inv = investimentos.get(i);

            if (inv.getPerfil() == perfil) {
                Sugestao s = new Sugestao(inv, percentual, valorPorInvestimento);
                s.exibir();

                double rendimento = s.simularRendimento(meses);
                totalFinal = totalFinal + rendimento;

                System.out.println("   Apos " + meses + " meses: R$ " + rendimento);
                System.out.println();
            }
        }

        double lucro = totalFinal - valorTotal;

        totalFinal = (int)(totalFinal * 100);
        totalFinal = totalFinal / 100;
        lucro = (int)(lucro * 100);
        lucro = lucro / 100;

        System.out.println("Valor total apos " + meses + " meses: R$ " + totalFinal);
        System.out.println("Lucro estimado: R$ " + lucro);
    }
}
