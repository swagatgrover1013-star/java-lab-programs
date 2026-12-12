import java.sql.*;

/**
 * Experiment 16: Transaction management and SQLException handling.
 * A money transfer is two updates (debit + credit). Auto-commit is disabled so both
 * succeed together (commit) or neither is applied (rollback). On failure, the SQL state,
 * vendor error code and message are displayed.
 */
public class Exp16_Transactions {

    static final String URL = "jdbc:h2:./data/labdb";

    static void transfer(Connection con, int fromAcc, int toAcc, double amount) {
        System.out.printf("%nTransfer Rs %.2f from A/c %d to A/c %d%n", amount, fromAcc, toAcc);
        try {
            con.setAutoCommit(false);                               // start transaction

            try (PreparedStatement debit = con.prepareStatement(
                         "UPDATE Account SET balance = balance - ? WHERE acc_no = ?");
                 PreparedStatement credit = con.prepareStatement(
                         "UPDATE Account SET balance = balance + ? WHERE acc_no = ?")) {

                debit.setDouble(1, amount);
                debit.setInt(2, fromAcc);
                int d = debit.executeUpdate();                      // step 1
                if (d == 0) throw new SQLException("Source account " + fromAcc + " not found", "02000", 1001);
                System.out.println("  step 1: debit done (not yet committed)");

                credit.setDouble(1, amount);
                credit.setInt(2, toAcc);
                int c = credit.executeUpdate();                     // step 2
                if (c == 0) throw new SQLException("Target account " + toAcc + " not found", "02000", 1002);
                System.out.println("  step 2: credit done");
            }

            con.commit();                                           // both succeeded
            System.out.println("  COMMIT  -> transfer successful");
        } catch (SQLException e) {
            System.out.println("  ERROR   -> " + e.getClass().getSimpleName());
            System.out.println("     SQL state  : " + e.getSQLState());
            System.out.println("     Error code : " + e.getErrorCode());
            System.out.println("     Message    : " + firstLine(e.getMessage()));
            try {
                con.rollback();                                     // undo step 1 if it ran
                System.out.println("  ROLLBACK -> all changes of this transaction undone");
            } catch (SQLException ex) {
                System.out.println("  rollback failed: " + ex.getMessage());
            }
        } finally {
            try { con.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }

    static String firstLine(String s) {
        int i = s.indexOf('\n');
        s = i < 0 ? s : s.substring(0, i);
        return s.replaceAll(";? *SQL statement:.*$", "");
    }

    static void showBalances(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT acc_no, holder, balance FROM Account ORDER BY acc_no")) {
            double total = 0;
            StringBuilder sb = new StringBuilder("  Balances: ");
            while (rs.next()) {
                sb.append(String.format("%d-%s=%.2f  ", rs.getInt(1), rs.getString(2), rs.getDouble(3)));
                total += rs.getDouble(3);
            }
            System.out.println(sb + "| total=" + String.format("%.2f", total));
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, "sa", "")) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate("DROP TABLE IF EXISTS Account");
                st.executeUpdate("CREATE TABLE Account(acc_no INT PRIMARY KEY, holder VARCHAR(30),"
                        + " balance DOUBLE NOT NULL CHECK (balance >= 0))");
                st.executeUpdate("INSERT INTO Account VALUES (101, 'Asha', 5000), (102, 'Ravi', 2000)");
            }
            showBalances(con);

            transfer(con, 101, 102, 1500);      // case 1: success
            showBalances(con);

            transfer(con, 102, 101, 9000);      // case 2: CHECK(balance >= 0) violated in step 1
            showBalances(con);

            transfer(con, 101, 999, 500);       // case 3: step 1 succeeds, step 2 fails -> rollback undoes step 1
            showBalances(con);

            System.out.println("\nCase 4: invalid SQL -> SQLSyntaxErrorException");
            try (Statement st = con.createStatement()) {
                st.executeQuery("SELEC * FROM Account");
            } catch (SQLException e) {
                System.out.println("  " + e.getClass().getSimpleName());
                System.out.println("     SQL state  : " + e.getSQLState() + "  (class 42 = syntax error / access rule)");
                System.out.println("     Error code : " + e.getErrorCode());
                System.out.println("     Message    : " + firstLine(e.getMessage()));
            }

            System.out.println("\nThe total stays 7000.00 in every case: money is never created or lost.");
        }
    }
}
