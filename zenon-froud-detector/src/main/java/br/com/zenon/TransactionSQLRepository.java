package br.com.zenon;

import com.mysql.cj.xdevapi.PreparableStatement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository {

    public static final int JDBC_BATCH_SIZE = 1000;

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        String sql = """
                SELECT
                    id,
                    step,
                    `type`,
                    amount,
                    name_origin,
                    old_balance_origin,
                    new_balance_origin,
                    name_recipient,
                    old_balance_recipient,
                    new_balance_recipient,
                    is_fraud,
                    is_flagged_fraud 
                FROM zenon_frauds.transactions
                 where name_origin =  ?
                ORDER BY step
                LIMIT 1
                 """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
            ){
            stmt.setString(1, originName);

            try (ResultSet rs = stmt.executeQuery();){
                if(rs.next()) {
                    Transaction transaction = mapResultSetToTransaction(rs);
                    return Optional.of(transaction);
                } else {
                    IO.println("Transação não encontrada para o cliente %s".formatted(originName));
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(Transaction transaction) {
        String sql = """
            insert into transactions (step, `type`, amount, name_origin, old_balance_origin, new_balance_origin, name_recipient,
            old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud)
            values (?,?,?,?,?,?,?,?,?,?,?)
        """;
        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);){
            stmt.setInt(1, transaction.step());
            stmt.setString(2, transaction.type().name());
            stmt.setBigDecimal(3, transaction.amount());
            stmt.setString(4, transaction.origin().name());
            stmt.setBigDecimal(5, transaction.origin().oldBalance());
            stmt.setBigDecimal(6, transaction.origin().newBalance());
            stmt.setString(7, transaction.recipient().name());
            stmt.setBigDecimal(8, transaction.recipient().oldBalance());
            stmt.setBigDecimal(9, transaction.recipient().newBalance());
            stmt.setBoolean(10,transaction.isFraud());
            stmt.setBoolean(11,transaction.isFlaggedFraud());
            stmt.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar nova transação: ",e);
        }
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) {
        try {
            return new Transaction(
                    rs.getInt("step"),
                    TransactionType.valueOf(rs.getString("type")),
                    rs.getBigDecimal("amount"),
                    new TransactionCustomer(
                            rs.getString("name_origin"),
                            rs.getBigDecimal("old_balance_origin"),
                            rs.getBigDecimal("new_balance_origin")
                    ),
                    new TransactionCustomer(
                            rs.getString("name_recipient"),
                            rs.getBigDecimal("old_balance_recipient"),
                            rs.getBigDecimal("new_balance_recipient")
                    ),
                    rs.getBoolean("is_fraud"),
                    rs.getBoolean("is_flagged_fraud")
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveAll(List<Transaction> transactions) {
        String sql = """
            insert into transactions (step, `type`, amount, name_origin, old_balance_origin, new_balance_origin, name_recipient,
            old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud)
            values (?,?,?,?,?,?,?,?,?,?,?)
        """;

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);

            int count = 0;
            try (PreparedStatement stmt = conn.prepareStatement(sql);) {
                for (Transaction transaction : transactions) {
                    stmt.setInt(1, transaction.step());
                    stmt.setString(2, transaction.type().name());
                    stmt.setBigDecimal(3, transaction.amount());
                    stmt.setString(4, transaction.origin().name());
                    stmt.setBigDecimal(5, transaction.origin().oldBalance());
                    stmt.setBigDecimal(6, transaction.origin().newBalance());
                    stmt.setString(7, transaction.recipient().name());
                    stmt.setBigDecimal(8, transaction.recipient().oldBalance());
                    stmt.setBigDecimal(9, transaction.recipient().newBalance());
                    stmt.setBoolean(10, transaction.isFraud());
                    stmt.setBoolean(11, transaction.isFlaggedFraud());
                    stmt.addBatch();
                    count++;
                    if (count % JDBC_BATCH_SIZE == 0) {
                        IO.println("Executando batch");
                        stmt.executeBatch();
                        conn.commit();
                    }
                }
                IO.println("Executando batch final");
                stmt.executeBatch();
                conn.commit();
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                try{
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException("Erro ao executar rollback: ", ex);
                }
                throw new RuntimeException("Erro ao salvar nova transação: ", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar no banco de dados: ",e);
        }
    }

    public void deleteAll() {
        try (Connection conn = ConnectionFactory.getConnection();
        PreparedStatement stmt = conn.prepareStatement("delete from transactions");) {
            stmt.execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
