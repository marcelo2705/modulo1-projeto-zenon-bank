package br.com.zenon;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FroundAnalyzer {

    private final List<Transaction> transaction;

    public FroundAnalyzer(List<Transaction> transaction) {
        this.transaction = transaction;
    }

    public long countFroud() {
        return fraudStream()
                .count();
    }

    public List<BigDecimal> findsHighestValuesFrauds(int limit){
        return highValueFraudSteam()
                .limit(limit)
                .map(Transaction::amount)
                .toList();
    }



    public List<String> findsHighestSuspects(int limit){
        return highValueFraudSteam()
                .map(transaction -> transaction.origin().name())
                .distinct()
                .limit(limit)
                .toList();
    }

    public BigDecimal calculateTotalFraudLoss() {
        return fraudStream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType, Long> countFraudsByType() {
        return fraudStream()
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
    }

    private Stream<Transaction> fraudStream() {
        return transaction.stream()
                .filter(Transaction::isFraud);
    }

    private Stream<Transaction> highValueFraudSteam() {
        return fraudStream()
                .sorted(Comparator.comparing(Transaction::amount).reversed());
    }
}

