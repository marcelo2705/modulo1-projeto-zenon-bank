package br.com.zenon;

import java.math.BigDecimal;

public record TransactionCostumer (String nameOrig, BigDecimal oldBalance, BigDecimal newBalance) {
}
