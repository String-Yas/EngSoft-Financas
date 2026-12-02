public class Investimento {

    private String nome;
    private double taxaMensal;
    private PerfilInvestidor perfil;

    public Investimento(String nome, double taxaMensal, PerfilInvestidor perfil) {
        this.nome = nome;
        this.taxaMensal = taxaMensal;
        this.perfil = perfil;
    }

    public String getNome() {
        return nome;
    }

    public double getTaxaMensal() {
        return taxaMensal;
    }

    public PerfilInvestidor getPerfil() {
        return perfil;
    }

    public void exibir() {
        System.out.println("- " + nome + " | Taxa: " + taxaMensal + "% ao mes | Perfil: " + perfil);
    }
}
