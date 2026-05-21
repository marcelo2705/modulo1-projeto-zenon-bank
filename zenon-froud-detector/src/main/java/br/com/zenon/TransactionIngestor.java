package br.com.zenon;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TransactionIngestor {

    private static final long FROUND_LIMIT = 100_000;

    public List<Transaction> read (String filename) {
        try {
            return Files.readAllLines(Path.of(filename)).
                    stream()
                    .skip(1)
                    .limit(FROUND_LIMIT)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Transaction> readOldScholl (String filename) {

        List<Transaction> transactions = new ArrayList<>();

        try(FileInputStream fis = new FileInputStream(filename);
        Scanner scanner = new Scanner(fis, "UTF-8" )){
        int lineCount = 0;

        while(scanner.hasNextLine()){
            String line = scanner.nextLine();
            lineCount++;

            if(lineCount == 1) continue;
            if(lineCount > 1001) break;

            var transaction = parseTransaction(line);
            transactions.add(transaction.get());
        }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return transactions;
    }

    private Optional<Transaction> parseTransaction(String line) {
        try {
            String[] chunks = line.split(",");

            int step = Integer.parseInt(chunks[0]);
            TransactionType type = TransactionType.valueOf(chunks[1]);

            BigDecimal amount = new BigDecimal(chunks[2]);

            var origin = new TransactionCustomer(
                    chunks[3],
                    new BigDecimal(chunks[4]),
                    new BigDecimal(chunks[5])
            );

            var recipient = new TransactionCustomer(
                    chunks[6],
                    new BigDecimal(chunks[7]),
                    new BigDecimal(chunks[8])
            );

            boolean isFraud = "1".equals(chunks[9]);

            boolean isFlaggedFraud = "1".equals(chunks[10]);

            return Optional.of(new Transaction(
                    step,
                    type,
                    amount,
                    origin,
                    recipient,
                    isFraud,
                    isFlaggedFraud
            ));
        } catch (Exception e) {
            System.err.println("Erro ao fazer parse:" + line + " - " + e);
        }
        return Optional.empty();
    }
}
