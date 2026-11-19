public class Meta {

    private double valorLimite;
    private double valorGasto;
    private Categoria categoria;

    public Meta(double valorLimite, Categoria categoria) {
        this.valorLimite = valorLimite;
        this.valorGasto = 0.0;
        this.categoria = categoria;
    }

    public double getValorLimite() {
        return valorLimite;
    }

    public double getValorGasto() {
        return valorGasto;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void adicionarGasto(double valor) {
        this.valorGasto = this.valorGasto + valor;
    }

    public double getValorRestante() {
        return valorLimite - valorGasto;
    }

    public double getPorcentagemGasta() {
        return (valorGasto / valorLimite) * 100;
    }

    public boolean estourouMeta() {
        if (valorGasto > valorLimite) {
            return true;
        } else {
            return false;
        }
    }

    public void exibir() {
        int porcentagem = (int) getPorcentagemGasta();

        System.out.println("Meta: " + categoria
                + " | Limite: R$ " + valorLimite
                + " | Gasto: R$ " + valorGasto
                + " | Restante: R$ " + getValorRestante()
                + " | " + porcentagem + "% usado");
    }
}
