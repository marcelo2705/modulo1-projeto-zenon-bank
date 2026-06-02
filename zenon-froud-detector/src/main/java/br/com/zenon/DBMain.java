package br.com.zenon;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class DBMain {
    void main() {
        ConnectionFactory.getConnection();

        TransactionSQLRepository repository = new TransactionSQLRepository();

        TransactionIngestor transactionIngestor = new TransactionIngestor();

        long startTimeSQL = System.nanoTime();
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
        IO.println(transactions.size());
        transactions.forEach(repository::save);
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
