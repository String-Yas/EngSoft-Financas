public class Assinatura {

    private String nome;
    private double valorMensal;
    private boolean ativa;

    public Assinatura(String nome, double valorMensal) {
        this.nome = nome;
        this.valorMensal = valorMensal;
        this.ativa = true;
    }

    public String getNome() {
        return nome;
    }

    public double getValorMensal() {
        return valorMensal;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void cancelar() {
        this.ativa = false;
    }

    public void exibir() {
        String status;
        if (ativa) {
            status = "ATIVA";
        } else {
            status = "CANCELADA";
        }
        System.out.println("- " + nome + " | R$ " + valorMensal + "/mes | " + status);
    }
}
