package br.com.zenon;

import java.math.BigDecimal;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {

        new Transaction(1,TransactionType.PAYMENT,new BigDecimal("9838.64"),
                new TransactionCostumer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCostumer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                false, false);

        new Transaction(743,TransactionType.CASH_OUT,new BigDecimal("850002.52"),
                new TransactionCostumer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCostumer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true, false);
    }
}
