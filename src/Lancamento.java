public class Lancamento {

    private String descricao;
    private double valor;
    private TipoLancamento tipo;

    public Lancamento(String descricao, double valor, TipoLancamento tipo) {
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public TipoLancamento getTipo() {
        return tipo;
    }

    public void exibir() {
        System.out.println("- " + descricao + " | R$ " + valor + " | " + tipo);
    }
}
