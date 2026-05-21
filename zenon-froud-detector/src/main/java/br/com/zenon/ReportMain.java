package br.com.zenon;

public class ReportMain {
    static void main() {
        TransactionReport transactionReport = new TransactionReport();

        TransactionReport.Statistics statistics = transactionReport.genereteReport("data/PS_20174392719_1491204439457_log.csv");

        IO.println("""
              Total de linhas: %d
              Total de fraudes: %d
              Valor total de transacionado: %s 
              """.formatted(statistics.totalTransactions(), statistics.totalFrauds(), statistics.totalAmount()));

    }
}
