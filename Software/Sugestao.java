public class Sugestao {

    private Investimento investimento;
    private double percentual;
    private double valorInvestido;

    public Sugestao(Investimento investimento, double percentual, double valorInvestido) {
        this.investimento = investimento;
        this.percentual = percentual;
        this.valorInvestido = valorInvestido;
    }

    public Investimento getInvestimento() {
        return investimento;
    }

    public double getPercentual() {
        return percentual;
    }

    public double getValorInvestido() {
        return valorInvestido;
    }

    public double simularRendimento(int meses) {
        double taxa = investimento.getTaxaMensal() / 100;
        double valor = valorInvestido;

        for (int i = 0; i < meses; i++) {
            valor = valor + (valor * taxa);
        }

        valor = (int)(valor * 100);
        valor = valor / 100;

        return valor;
    }

    public void exibir() {
        int p = (int) percentual;
        System.out.println("- " + investimento.getNome()
                + " | " + p + "% da carteira"
                + " | Valor: R$ " + valorInvestido
                + " | Taxa: " + investimento.getTaxaMensal() + "% ao mes");
    }
}
