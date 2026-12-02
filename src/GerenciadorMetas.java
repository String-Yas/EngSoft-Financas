import java.util.ArrayList;

public class GerenciadorMetas {
    private ArrayList<Meta> metas;
    private ArrayList<Gasto> gastos;

    public GerenciadorMetas() {
        this.metas = new ArrayList<>();
        this.gastos = new ArrayList<>();
    }

    public void definirMeta(double valorLimite, Categoria categoria) {
        // Validação opcional: evita duplicar metas para a mesma categoria
        for (int i = 0; i < metas.size(); i++) {
            Meta m = metas.get(i);
            if (m.getCategoria() == categoria) {
                System.out.println("Ja existe uma meta para " + categoria + ".");
                return;
            }
        }

        Meta novaMeta = new Meta(valorLimite, categoria);
        metas.add(novaMeta);
        System.out.println("Parametro de limite definido para " + categoria + ": R$ " + valorLimite);
    }

    // RF-03: Classificacao Automatica e RF-08: Alertas Nativos
    public void registrarGastoComClassificacaoAutomatica(String descricao, double valor) {
        // Logica do RF-03: Classifica automaticamente por palavra-chave
        Categoria categoriaClassificada = Categoria.OUTROS;
        String descUpper = descricao.toUpperCase();

        if (descUpper.contains("IFOOD") || descUpper.contains("MCDONALDS") || descUpper.contains("MERCADO") || descUpper.contains("RESTAURANTE")) {
            categoriaClassificada = Categoria.ALIMENTACAO;
        } else if (descUpper.contains("UBER") || descUpper.contains("METRO") || descUpper.contains("POSTO") || descUpper.contains("GASOLINA")) {
            categoriaClassificada = Categoria.TRANSPORTE;
        } else if (descUpper.contains("NETFLIX") || descUpper.contains("CINEMA") || descUpper.contains("SHOW") || descUpper.contains("BAR")) {
            categoriaClassificada = Categoria.LAZER;
        } else if (descUpper.contains("ALUGUEL") || descUpper.contains("LUZ") || descUpper.contains("AGUA")) {
            categoriaClassificada = Categoria.MORADIA;
        }

        System.out.println("[RF-03] Gasto classificado automaticamente na categoria: " + categoriaClassificada);

        // Salva o gasto categorizado
        Gasto novoGasto = new Gasto(descricao, valor, categoriaClassificada);
        gastos.add(novoGasto);

        // Logica do RF-08: Verifica parametros e gera alertas
        for (Meta m : metas) {
            if (m.getCategoria() == Categoria.TOTAL || m.getCategoria() == categoriaClassificada) {
                m.adicionarGasto(valor);

                if (m.estourouMeta()) {
                    System.out.println("\n?? [ALERTA RF-08] ATENCAO: Voce estourou o teto limite estipulado para " + m.getCategoria() + "!");
                    System.out.println("Limite: R$ " + m.getValorLimite() + " | Atual: R$ " + m.getValorGasto());
                }
            }
        }
    }

    // ADICIONADO: Metodo que resolve o erro "Cannot resolve method 'listarMetas'"
    public void listarMetas() {
        System.out.println("\nMetas cadastradas");

        if (metas.size() == 0) {
            System.out.println("Nenhuma meta cadastrada ainda.");
            return;
        }

        for (int i = 0; i < metas.size(); i++) {
            metas.get(i).exibir();
        }
    }

    // ADICIONADO: Metodo que resolve o erro "Cannot resolve method 'listarGastos'"
    public void listarGastos() {
        System.out.println("\nGastos registrados");

        if (gastos.size() == 0) {
            System.out.println("Nenhum gasto registrado.");
            return;
        }

        for (int i = 0; i < gastos.size(); i++) {
            gastos.get(i).exibir();
        }
    }

    public ArrayList<Gasto> getGastos() { return gastos; }
    public ArrayList<Meta> getMetas() { return metas; }
}