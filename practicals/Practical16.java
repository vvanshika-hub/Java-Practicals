import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Practical16 {
    static void transfer(Connection db, int from, int to, int amount) throws SQLException {
        if (amount <= 0 || from == to) throw new IllegalArgumentException("Invalid transfer.");
        db.setAutoCommit(false);
        try (PreparedStatement debit = db.prepareStatement(
                     "UPDATE account SET balance = balance - ? WHERE id = ? AND balance >= ?");
             PreparedStatement credit = db.prepareStatement(
                     "UPDATE account SET balance = balance + ? WHERE id = ?")) {
            debit.setInt(1, amount);
            debit.setInt(2, from);
            debit.setInt(3, amount);
            if (debit.executeUpdate() != 1) throw new SQLException("Check source account and balance.");

            credit.setInt(1, amount);
            credit.setInt(2, to);
            if (credit.executeUpdate() != 1) throw new SQLException("Destination account missing.", "02000");
            db.commit();
            System.out.println("Committed transfer of Rs. " + amount);
        } catch (SQLException e) {
            db.rollback();
            throw e;
        } finally {
            db.setAutoCommit(true);
        }
    }

    static String balances(Connection db) throws SQLException {
        StringBuilder result = new StringBuilder();
        try (Statement sql = db.createStatement();
             ResultSet rows = sql.executeQuery("SELECT id, balance FROM account ORDER BY id")) {
            while (rows.next()) {
                if (result.length() > 0) result.append(", ");
                result.append(rows.getInt("id")).append(" = ").append(rows.getInt("balance"));
            }
        }
        return result.toString();
    }

    public static void main(String[] args) throws SQLException {
        try (Connection db = LabDb.open()) {
            try (Statement sql = db.createStatement()) {
                sql.executeUpdate("CREATE TEMPORARY TABLE account (id INT PRIMARY KEY, balance INT NOT NULL) ENGINE=InnoDB");
                sql.executeUpdate("INSERT INTO account VALUES (1, 5000), (2, 3000)");
            }
            System.out.println("Initial balances: " + balances(db));
            transfer(db, 1, 2, 500);
            String committed = balances(db);
            System.out.println("After commit: " + committed);
            // Account 99 is absent. The earlier debit must be undone.
            try {
                transfer(db, 1, 99, 100);
                throw new IllegalStateException("The invalid transfer succeeded.");
            } catch (SQLException e) {
                if (!"02000".equals(e.getSQLState())) throw e;
                System.out.println("Rolled back: " + e.getMessage());
                System.out.println("SQL state: " + e.getSQLState() + ", error code: " + e.getErrorCode());
            }
            String afterRollback = balances(db);
            System.out.println("After rollback: " + afterRollback);
            if (!committed.equals(afterRollback)) throw new IllegalStateException("Balance mismatch.");
            LabDb.saveResult(db, 16, "Balances after commit and rollback: " + afterRollback);
        }
    }
}
