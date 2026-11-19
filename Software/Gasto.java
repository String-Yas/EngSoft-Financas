public class Gasto {

    private String descricao;
    private double valor;
    private Categoria categoria;

    public Gasto(String descricao, double valor, Categoria categoria) {
        this.descricao = descricao;
        this.valor = valor;
        this.categoria = categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void exibir() {
        System.out.println("- " + descricao + " | R$ " + valor + " | Categoria: " + categoria);
    }
}
