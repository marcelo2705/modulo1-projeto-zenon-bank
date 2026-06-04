package br.com.zenon;

import java.util.List;
import java.util.stream.Stream;

public class IngestionMain {
    void main() {
        ConnectionFactory.getConnection();

        TransactionSQLRepository repository = new TransactionSQLRepository();

        EfficientTransactionIngestor transactionIngestor = new EfficientTransactionIngestor();

        repository.deleteAll();

        long startTimeSQL = System.nanoTime();
        transactionIngestor.readAsBatch("data/PS_20174392719_1491204439457_log.csv", repository::saveAll);

        //repository.saveAll(transactions); //9 segundos com batch, com rewriteBatchedStatements=true 1,5 segundos
        long endTimeSQL = System.nanoTime();
        IO.println("Tempo de inserção - SQL : " + (endTimeSQL - startTimeSQL) / 1_000_000.0 + "ms");


        /*Transaction transaction = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9838.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                false, false);

        repository.save(transaction);

        Optional<Transaction> transactionFind =  repository.findByOriginName("C1231006815");
        transactionFind.ifPresent(IO::println);
        repository.findByOriginName("TESTENAOENCONTRAR");*/


    }
}
