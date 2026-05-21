package br.com.zenon;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

    private static final long FROUND_LIMIT = 100_000;

    private record ReportTransaction(BigDecimal amount, boolean isFroud){
    }

    public record Statistics(long totalTransactions, long totalFrauds, BigDecimal totalAmount){
        private static final Statistics ZERO = new Statistics(0, 0, BigDecimal.ZERO);

        private Statistics addReportTransaction (ReportTransaction rt){
            return new Statistics(totalTransactions + 1, totalFrauds + (rt.isFroud ? 1 : 0), totalAmount.add(rt.amount));
        }

        private Statistics addStatistics (Statistics other){
            return new Statistics(totalTransactions + other.totalTransactions, totalFrauds + other.totalFrauds, totalAmount.add(other.totalAmount));
        }
    }


    public Statistics genereteReport(String filename) {
        Path path = Path.of(filename);
        try (Stream<String> lines = Files.lines(path)){
            return lines.limit(FROUND_LIMIT)
                    .skip(1)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .reduce(Statistics.ZERO, Statistics::addReportTransaction, Statistics::addStatistics);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Optional<ReportTransaction> parseTransaction(String line) {
        try {
            String[] chunks = line.split(",");

            BigDecimal amount = new BigDecimal(chunks[2]);
            boolean isFraud = "1".equals(chunks[9]);

            return Optional.of(new ReportTransaction(
                    amount,
                    isFraud
            ));
        } catch (Exception e) {
            System.err.println("Erro ao fazer parse:" + line + " - " + e);
        }
        return Optional.empty();
    }
}
