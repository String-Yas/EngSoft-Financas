public class SimuladorDividas {

    public void simularDivida(double valorInicial, double taxaJurosMensal, int meses) {
        System.out.println("\nSimulacao de Divida");
        System.out.println("Valor inicial: R$ " + valorInicial);
        System.out.println("Taxa de juros mensal: " + taxaJurosMensal + "%");
        System.out.println("Periodo: " + meses + " meses\n");

        double taxa = taxaJurosMensal / 100;
        double valor = valorInicial;

        for (int i = 1; i <= meses; i++) {
            valor = valor + (valor * taxa);

            double valorMes = valor;
            valorMes = (int)(valorMes * 100);
            valorMes = valorMes / 100;

            System.out.println("Mes " + i + ": R$ " + valorMes);
        }

        double total = valor;
        double juros = valor - valorInicial;

        total = (int)(total * 100);
        total = total / 100;
        juros = (int)(juros * 100);
        juros = juros / 100;

        System.out.println("\nValor final da divida: R$ " + total);
        System.out.println("Total de juros pagos: R$ " + juros);
    }

    public void simularParcelamento(double valorTotal, double taxaJurosMensal, int parcelas) {
        System.out.println("\nSimulacao de Parcelamento");
        System.out.println("Valor a parcelar: R$ " + valorTotal);
        System.out.println("Taxa de juros mensal: " + taxaJurosMensal + "%");
        System.out.println("Numero de parcelas: " + parcelas + "\n");

        double taxa = taxaJurosMensal / 100;
        double montante = valorTotal;

        for (int i = 0; i < parcelas; i++) {
            montante = montante + (montante * taxa);
        }

        double valorParcela = montante / parcelas;
        double totalPago = valorParcela * parcelas;
        double jurosTotal = totalPago - valorTotal;

        valorParcela = (int)(valorParcela * 100);
        valorParcela = valorParcela / 100;
        totalPago = (int)(totalPago * 100);
        totalPago = totalPago / 100;
        jurosTotal = (int)(jurosTotal * 100);
        jurosTotal = jurosTotal / 100;

        System.out.println("Valor de cada parcela: R$ " + valorParcela);
        System.out.println("Total pago no final: R$ " + totalPago);
        System.out.println("Juros total pago: R$ " + jurosTotal);
    }
}
