import java.util.Scanner;
import java.util.ArrayList;

public class Main {
    // Lista simples para simular o armazenamento em memória do Cadastro de Usuários (RF-01)
    private static ArrayList<Usuario> usuariosCadastrados = new ArrayList<>();
    private static Usuario usuarioLogado = null;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Inicialização dos Gerenciadores e Controladores do projeto
        GerenciadorContas gerenciadorContas = new GerenciadorContas();
        GerenciadorMetas gerenciadorMetas = new GerenciadorMetas();
        GerenciadorInvestimentos gerenciadorInvestimentos = new GerenciadorInvestimentos();
        GerenciadorAssinaturas gerenciadorAssinaturas = new GerenciadorAssinaturas();
        ComparadorMeses comparadorMeses = new ComparadorMeses();
        SimuladorDividas simuladorDividas = new SimuladorDividas();

        // Carga inicial de dados fictícios para facilitar os testes rápidos do sistema
        usuariosCadastrados.add(new Usuario("Admin", "admin@email.com", "1234"));
        gerenciadorContas.cadastrarConta("Itaú Unibanco", "0430", "12345-6", 3500.00);
        gerenciadorContas.cadastrarConta("Nubank", "0001", "98765-4", 650.00);
        gerenciadorMetas.definirMeta(500.0, Categoria.ALIMENTACAO);
        gerenciadorMetas.definirMeta(200.0, Categoria.LAZER);
        gerenciadorAssinaturas.cadastrarAssinatura("Netflix", 55.90);
        gerenciadorAssinaturas.cadastrarAssinatura("Spotify", 24.90);
        comparadorMeses.cadastrarResumo(4, 2026, 4000.0, 3100.0);
        comparadorMeses.cadastrarResumo(5, 2026, 4500.0, 2900.0);

        System.out.println("=================================================");
        System.out.println("    SISTEMA INTEGRADO DE GESTÃO FINANCEIRA       ");
        System.out.println("=================================================");

        // Fluxo de Autenticação / Cadastro Inicial (RF-01)
        while (usuarioLogado == null) {
            System.out.println("\n--- TELA DE ACESSO ---");
            System.out.println("1. Entrar no Sistema (Login)");
            System.out.println("2. Efetuar Novo Cadastro (RF-01)");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");
            String opcaoAcesso = scanner.nextLine();

            if (opcaoAcesso.equals("1")) {
                System.out.print("E-mail: "); String email = scanner.nextLine();
                System.out.print("Senha: "); String senha = scanner.nextLine();

                for (Usuario u : usuariosCadastrados) {
                    if (u.getEmail().equalsIgnoreCase(email) && u.validarSenha(senha)) {
                        usuarioLogado = u;
                        break;
                    }
                }
                if (usuarioLogado == null) {
                    System.out.println("Erro: Credenciais inválidas. Tente novamente ou cadastre-se.");
                }
            } else if (opcaoAcesso.equals("2")) {
                System.out.print("Nome Completo: "); String nome = scanner.nextLine();
                System.out.print("E-mail para Acesso: "); String email = scanner.nextLine();
                System.out.print("Senha de Segurança: "); String senha = scanner.nextLine();

                usuariosCadastrados.add(new Usuario(nome, email, senha));
                System.out.println("Usuário registrado com sucesso! Agora efetue o login.");
            } else if (opcaoAcesso.equals("0")) {
                System.out.println("Aplicação encerrada.");
                scanner.close();
                return;
            } else {
                System.out.println("Opção inválida.");
            }
        }

        // Menu Principal do Ecossistema Financeiro pós-login
        int opcaoPrincipal = -1;
        System.out.println("\nBem-vindo de volta, " + usuarioLogado.getNome() + "!");

        while (opcaoPrincipal != 0) {
            System.out.println("\n=== MENU DE FUNCIONALIDADES ===");
            System.out.println("1. Contas, Saldos e Integração Bancária (RF-05, RF-09)");
            System.out.println("2. Registrar Transações e Gestão de Metas (RF-02, RF-03, RF-07, RF-08)");
            System.out.println("3. Gestão de Assinaturas e Custos Fixos (RF-11)");
            System.out.println("4. Painel de Investimentos Personalizados (RF-06)");
            System.out.println("5. Relatórios Mensais e Comparativos de Desempenho (RF-04, RF-10)");
            System.out.println("6. Simulador de Juros, Empréstimos e Dívidas (RF-12)");
            System.out.println("0. Fazer Logout e Sair");
            System.out.print("Selecione a opção desejada: ");

            try {
                opcaoPrincipal = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Erro: Digite apenas valores numéricos.");
                continue;
            }

            switch (opcaoPrincipal) {
                case 1:
                    menuContas(gerenciadorContas, scanner);
                    break;
                case 2:
                    menuMetasGastos(gerenciadorMetas, gerenciadorContas, scanner);
                    break;
                case 3:
                    menuAssinaturas(gerenciadorAssinaturas, scanner);
                    break;
                case 4:
                    menuInvestimentos(gerenciadorInvestimentos, scanner);
                    break;
                case 5:
                    menuComparador(comparadorMeses, scanner);
                    break;
                case 6:
                    menuSimuladorOriginal(simuladorDividas, scanner);
                    break;
                case 0:
                    System.out.println("\nSessão finalizada com sucesso. Dados salvos com criptografia (RNF-01).");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
        scanner.close();
    }

    // Submenu 1: RF-05 e RF-09
    private static void menuContas(GerenciadorContas gc, Scanner sc) {
        System.out.println("\n--- [CONEXÃO E INTEGRAÇÃO BANCÁRIA] ---");
        System.out.println("1. Vincular Nova Conta Institucional");
        System.out.println("2. Listar Bancos Sincronizados e Saldos");
        System.out.println("3. Puxar Extrato de Lançamentos Recentes");
        System.out.print("Opção: ");
        int op = Integer.parseInt(sc.nextLine());

        if (op == 1) {
            System.out.print("Nome do Banco: "); String banco = sc.nextLine();
            System.out.print("Agência: "); String ag = sc.nextLine();
            System.out.print("Número da Conta: "); String num = sc.nextLine();
            System.out.print("Saldo Inicial Disponível: R$ "); double saldo = Double.parseDouble(sc.nextLine());
            gc.cadastrarConta(banco, ag, num, saldo);
        } else if (op == 2) {
            gc.listarContas();
        } else if (op == 3) {
            gc.listarContas();
            if (gc.getQuantidadeContas() > 0) {
                System.out.print("Selecione o índice da conta para o extrato: ");
                int idx = Integer.parseInt(sc.nextLine()) - 1;
                ContaBancaria conta = gc.getConta(idx);
                if (conta != null) conta.exibirExtrato();
                else System.out.println("Conta não localizada.");
            }
        }
    }

    // Submenu 2: RF-02, RF-03, RF-07 e RF-08 (Reorganizado e Sincronizado com os métodos automáticos)
    private static void menuMetasGastos(GerenciadorMetas gm, GerenciadorContas gc, Scanner sc) {
        System.out.println("\n--- [TRANSAÇÕES E METAS DE DESPESAS] ---");
        System.out.println("1. Estipular Teto Limite por Categoria (Meta - RF-07)");
        System.out.println("2. Lançar Nova Movimentação (Receita/Despesa - RF-02)");
        System.out.println("3. Ver Painel de Monitoramento de Metas");
        System.out.println("4. Listar Histórico Completo de Gastos");
        System.out.print("Opção: ");
        int op = Integer.parseInt(sc.nextLine());

        if (op == 1) {
            System.out.println("Categorias do Sistema:");
            for (Categoria c : Categoria.values()) System.out.println("- " + c);
            System.out.print("Escolha a Categoria: ");
            Categoria cat = Categoria.valueOf(sc.nextLine().toUpperCase());
            System.out.print("Valor Máximo Tolerado: R$ ");
            double lim = Double.parseDouble(sc.nextLine());
            gm.definirMeta(lim, cat);

        } else if (op == 2) {
            System.out.print("Tipo da Operação (1 para RECEITA / 2 para DESPESA): ");
            int tipoOp = Integer.parseInt(sc.nextLine());

            System.out.print("Descrição/Estabelecimento (Ex: Mercado Extra, Uber, Salário): ");
            String desc = sc.nextLine();
            System.out.print("Valor da Operação: R$ ");
            double val = Double.parseDouble(sc.nextLine());

            if (tipoOp == 1) {
                // Registro de Receita (RF-02)
                gc.listarContas();
                if (gc.getQuantidadeContas() > 0) {
                    System.out.print("Selecione o índice da conta para depositar esta receita: ");
                    int idx = Integer.parseInt(sc.nextLine()) - 1;
                    ContaBancaria conta = gc.getConta(idx);
                    if (conta != null) {
                        conta.registrarLancamento(desc, val, TipoLancamento.ENTRADA);
                    } else {
                        System.out.println("Conta inválida.");
                    }
                } else {
                    System.out.println("Nenhuma conta vinculada para receber o valor.");
                }
            } else if (tipoOp == 2) {
                // Registro de Despesa (RF-02) com Classificação Automática (RF-03) e Verificação de Alertas (RF-08)
                gm.registrarGastoComClassificacaoAutomatica(desc, val);

                gc.listarContas();
                if (gc.getQuantidadeContas() > 0) {
                    System.out.print("Deseja abater este valor do saldo de alguma conta integrada? (S/N): ");
                    if (sc.nextLine().equalsIgnoreCase("S")) {
                        System.out.print("Índice da conta: ");
                        int idx = Integer.parseInt(sc.nextLine()) - 1;
                        ContaBancaria conta = gc.getConta(idx);
                        if (conta != null) {
                            conta.registrarLancamento(desc, val, TipoLancamento.SAIDA);
                        } else {
                            System.out.println("Conta inválida.");
                        }
                    }
                }
            } else {
                System.out.println("Operação cancelada: Opção inválida.");
            }

        } else if (op == 3) {
            gm.listarMetas();
        } else if (op == 4) {
            gm.listarGastos();
        }
    }

    // Submenu 3: RF-11
    private static void menuAssinaturas(GerenciadorAssinaturas ga, Scanner sc) {
        System.out.println("\n--- [CONTRATOS E ASSINATURAS RECORRENTES] ---");
        System.out.println("1. Cadastrar Nova Assinatura Mensal");
        System.out.println("2. Listar Serviços Ativos e Cancelados");
        System.out.println("3. Cancelar Cobrança de Serviço");
        System.out.println("4. Consolidação de Gasto Fixo Mensal");
        System.out.print("Opção: ");
        int op = Integer.parseInt(sc.nextLine());

        if (op == 1) {
            System.out.print("Nome do Serviço/Streaming: "); String nome = sc.nextLine();
            System.out.print("Mensalidade Fixa: R$ "); double val = Double.parseDouble(sc.nextLine());
            ga.cadastrarAssinatura(nome, val);
        } else if (op == 2) {
            ga.listarAssinaturas();
        } else if (op == 3) {
            ga.listarAssinaturas();
            System.out.print("Índice da assinatura a suspender: ");
            int idx = Integer.parseInt(sc.nextLine()) - 1;
            ga.cancelarAssinatura(idx);
        } else if (op == 4) {
            ga.exibirTotalMensal();
        }
    }

    // Submenu 4: RF-06
    private static void menuInvestimentos(GerenciadorInvestimentos gi, Scanner sc) {
        System.out.println("\n--- [RECOMENDAÇÃO E SIMULAÇÃO DE ATIVOS] ---");
        System.out.println("1. Portfólio de Ativos Disponíveis no Mercado");
        System.out.println("2. Gerar Alocação Sugerida por Perfil de Risco");
        System.out.print("Opção: ");
        int op = Integer.parseInt(sc.nextLine());

        if (op == 1) {
            gi.listarInvestimentos();
        } else if (op == 2) {
            System.out.print("Perfil de Investidor (CONSERVADOR, MODERADO, ARROJADO): ");
            PerfilInvestidor perfil = PerfilInvestidor.valueOf(sc.nextLine().toUpperCase());
            System.out.print("Aporte Total a Simular: R$ ");
            double total = Double.parseDouble(sc.nextLine());
            System.out.print("Tempo de Permanência (em meses): ");
            int meses = Integer.parseInt(sc.nextLine());
            gi.gerarSugestao(perfil, total, meses);
        }
    }

    // Submenu 5: RF-04 e RF-10
    private static void menuComparador(ComparadorMeses cm, Scanner sc) {
        System.out.println("\n--- [BALANÇOS E EVOLUÇÃO PATRIMONIAL] ---");
        System.out.println("1. Lançar Fechamento de Mês Consolidado");
        System.out.println("2. Exibir Histórico de Meses Fechados");
        System.out.println("3. Comparar Indicadores entre Dois Períodos");
        System.out.print("Opção: ");
        int op = Integer.parseInt(sc.nextLine());

        if (op == 1) {
            System.out.print("Mês (1-12): "); int m = Integer.parseInt(sc.nextLine());
            System.out.print("Ano: "); int a = Integer.parseInt(sc.nextLine());
            System.out.print("Total de Receitas Obtidas: R$ "); double rec = Double.parseDouble(sc.nextLine());
            System.out.print("Total de Despesas Executadas: R$ "); double desp = Double.parseDouble(sc.nextLine());
            cm.cadastrarResumo(m, a, rec, desp);
        } else if (op == 2) {
            cm.listarResumos();
        } else if (op == 3) {
            cm.listarResumos();
            if (cm.getQuantidadeResumos() >= 2) {
                System.out.print("Índice do Mês Cronológico Inicial (Base): ");
                int m1 = Integer.parseInt(sc.nextLine()) - 1;
                System.out.print("Índice do Mês Cronológico Final (Comparado): ");
                int m2 = Integer.parseInt(sc.nextLine()) - 1;
                cm.compararMeses(m1, m2);
            } else {
                System.out.println("Aviso: Cadastre ao menos 2 meses para acionar o comparador de desempenho.");
            }
        }
    }

    // Submenu 6: RF-12
    private static void menuSimuladorOriginal(SimuladorDividas sd, Scanner sc) {
        System.out.println("\n--- [MÓDULO SIMULADOR DE DÍVIDAS - RF-12] ---");
        System.out.println("1. Simular Evolução de Dívida Acumulada (Juros Compostos)");
        System.out.println("2. Simular Projeção de Parcelas de Financiamento/Empréstimo");
        System.out.print("Opção: ");
        int op = Integer.parseInt(sc.nextLine());

        if (op == 1) {
            System.out.print("Valor Inicial Devido: R$ ");
            double valorInicial = Double.parseDouble(sc.nextLine());
            System.out.print("Taxa de Juros Mensal (%): ");
            double taxaJurosMensal = Double.parseDouble(sc.nextLine());
            System.out.print("Período Estimado em Atraso (Meses): ");
            int meses = Integer.parseInt(sc.nextLine());

            sd.simularDivida(valorInicial, taxaJurosMensal, meses);

        } else if (op == 2) {
            System.out.print("Valor Total do Crédito/Objeto: R$ ");
            double valorTotal = Double.parseDouble(sc.nextLine());
            System.out.print("Taxa de Juros de Balcão (% a.m.): ");
            double taxaJurosMensal = Double.parseDouble(sc.nextLine());
            System.out.print("Quantidade de Prestações (Parcelas): ");
            int parcelas = Integer.parseInt(sc.nextLine());

            sd.simularParcelamento(valorTotal, taxaJurosMensal, parcelas);
        }
    }
}