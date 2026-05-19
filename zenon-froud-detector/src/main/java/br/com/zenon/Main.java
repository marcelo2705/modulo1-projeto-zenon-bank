package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {

        Transaction transaction1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9838.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                false, false);

        Transaction transaction2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true, false);

        IO.println(transaction1);
        IO.println(transaction2);

        IO.println("-----------------------------------------------");

        TransactionIngestor transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
        IO.println(transactions.size());
        transactions.stream().limit(10).forEach(IO::println);

        IO.println("-----------------------------------------------");

        List<Transaction> transactionsBadData = transactionIngestor.read("data/PS_BAD_DATA_log.csv");
        IO.println(transactionsBadData.size());
        transactionsBadData.stream().limit(10).forEach(IO::println);

        IO.println("-----------------------------------------------");

        FroundAnalyzer froundAnalyzer = new FroundAnalyzer(transactions);
        IO.println("Total de fraudes: " + froundAnalyzer.countFroud());

        List<BigDecimal> highestFraudsAmounts = froundAnalyzer.findsHighestValuesFrauds(3);
        IO.println("Top 3 fraudes: ");
        highestFraudsAmounts.forEach(amount -> IO.println("%.2f".formatted(amount)));

        List<String> suspects = froundAnalyzer.findsHighestSuspects(5);
        IO.println("Top 5 clientes suspeitos: ");
        suspects.forEach(IO::println);

        BigDecimal totalFroudLoss = froundAnalyzer.calculateTotalFraudLoss();
        IO.println("Total de fraudes: " + totalFroudLoss);

        Map<TransactionType, Long> fraudsByType = froundAnalyzer.countFraudsByType();
        IO.println("Fraudes por tipo: ");
        fraudsByType.forEach((type, count) -> IO.println(type + " - " + count));
    }
}
