import java.util.ArrayList;

public class ComparadorMeses {

    private ArrayList<ResumoMensal> resumos;

    public ComparadorMeses() {
        this.resumos = new ArrayList<>();
    }

    public void cadastrarResumo(int mes, int ano, double receitas, double despesas) {
        ResumoMensal novo = new ResumoMensal(mes, ano, receitas, despesas);
        resumos.add(novo);
        System.out.println("Resumo de " + mes + "/" + ano + " cadastrado.");
    }

    public void listarResumos() {
        System.out.println("\nResumos cadastrados");

        if (resumos.size() == 0) {
            System.out.println("Nenhum resumo cadastrado.");
            return;
        }

        for (int i = 0; i < resumos.size(); i++) {
            System.out.print((i + 1) + ". ");
            resumos.get(i).exibir();
        }
    }

    public int getQuantidadeResumos() {
        return resumos.size();
    }

    public void compararMeses(int indice1, int indice2) {
        if (indice1 < 0 || indice1 >= resumos.size()
                || indice2 < 0 || indice2 >= resumos.size()) {
            System.out.println("Indice invalido!");
            return;
        }

        ResumoMensal m1 = resumos.get(indice1);
        ResumoMensal m2 = resumos.get(indice2);

        System.out.println("\nComparacao entre " + m1.getMes() + "/" + m1.getAno()
                + " e " + m2.getMes() + "/" + m2.getAno());

        m1.exibir();
        m2.exibir();

        double diferencaReceitas = m2.getTotalReceitas() - m1.getTotalReceitas();
        double diferencaDespesas = m2.getTotalDespesas() - m1.getTotalDespesas();
        double diferencaSaldo = m2.getSaldo() - m1.getSaldo();

        diferencaReceitas = (int)(diferencaReceitas * 100);
        diferencaReceitas = diferencaReceitas / 100;
        diferencaDespesas = (int)(diferencaDespesas * 100);
        diferencaDespesas = diferencaDespesas / 100;
        diferencaSaldo = (int)(diferencaSaldo * 100);
        diferencaSaldo = diferencaSaldo / 100;

        System.out.println("\nDiferencas (mes 2 em relacao ao mes 1)");

        if (diferencaReceitas >= 0) {
            System.out.println("Receitas: +R$ " + diferencaReceitas);
        } else {
            System.out.println("Receitas: R$ " + diferencaReceitas);
        }

        if (diferencaDespesas >= 0) {
            System.out.println("Despesas: +R$ " + diferencaDespesas);
        } else {
            System.out.println("Despesas: R$ " + diferencaDespesas);
        }

        if (diferencaSaldo >= 0) {
            System.out.println("Saldo: +R$ " + diferencaSaldo);
        } else {
            System.out.println("Saldo: R$ " + diferencaSaldo);
        }
    }
}
