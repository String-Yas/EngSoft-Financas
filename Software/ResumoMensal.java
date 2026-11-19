public class ResumoMensal {

    private int mes;
    private int ano;
    private double totalReceitas;
    private double totalDespesas;

    public ResumoMensal(int mes, int ano, double totalReceitas, double totalDespesas) {
        this.mes = mes;
        this.ano = ano;
        this.totalReceitas = totalReceitas;
        this.totalDespesas = totalDespesas;
    }

    public int getMes() {
        return mes;
    }

    public int getAno() {
        return ano;
    }

    public double getTotalReceitas() {
        return totalReceitas;
    }

    public double getTotalDespesas() {
        return totalDespesas;
    }

    public double getSaldo() {
        return totalReceitas - totalDespesas;
    }

    public void exibir() {
        System.out.println(mes + "/" + ano
                + " | Receitas: R$ " + totalReceitas
                + " | Despesas: R$ " + totalDespesas
                + " | Saldo: R$ " + getSaldo());
    }
}
