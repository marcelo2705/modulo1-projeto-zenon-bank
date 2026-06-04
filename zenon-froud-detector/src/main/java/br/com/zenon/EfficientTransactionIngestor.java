package br.com.zenon;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int LINE_BATCH_SIZE = 2_500;

    public void readAsBatch (String filename, Consumer<List<Transaction>> batchConsumer) {
        try (ExecutorService executor = Executors.newFixedThreadPool(10);
             Stream<String> lines = Files.lines(Path.of(filename)).skip(1);){

            var iterator = lines.iterator();

            List<String> lineBatch = new ArrayList<>(LINE_BATCH_SIZE);
            while (iterator.hasNext()){
                String line = iterator.next();

                lineBatch.add(line);
                if (lineBatch.size() >= LINE_BATCH_SIZE){
                    IO.println("Executando batch");
                    List<String> currentLineBatch = List.copyOf(lineBatch);
                    executor.submit(() -> executarBatch(currentLineBatch, batchConsumer));
                    lineBatch.clear();
                }
            }

            if (!lineBatch.isEmpty()){
                IO.println("Executando batch final");
                List<String> currentLineBatch = List.copyOf(lineBatch);
                executor.submit(() -> executarBatch(currentLineBatch, batchConsumer));
            }



        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void executarBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
        var transactionsBatch = lineBatch.stream()
                .map(this::parseTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        batchConsumer.accept(transactionsBatch);
    }

    public void readAsStream (String filename, Consumer<Transaction> consumer) {
        try (Stream<String> lines = Files.lines(Path.of(filename))){

            lines
                .skip(1)
                .map(this::parseTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(consumer);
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
