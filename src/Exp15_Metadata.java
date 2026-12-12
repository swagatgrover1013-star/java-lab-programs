import java.sql.*;

/**
 * Experiment 15: ResultSetMetaData and DatabaseMetaData.
 * ResultSetMetaData -> information about the columns of a query result.
 * DatabaseMetaData  -> information about the database, the driver, its tables and columns.
 */
public class Exp15_Metadata {

    static final String URL = "jdbc:h2:./data/labdb";

    public static void main(String[] args) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, "sa", "");
             Statement st = con.createStatement()) {

            st.executeUpdate("DROP TABLE IF EXISTS Course");
            st.executeUpdate("""
                    CREATE TABLE Course (
                        code     VARCHAR(10) PRIMARY KEY,
                        title    VARCHAR(60) NOT NULL,
                        credits  INT,
                        fee      DECIMAL(10,2),
                        start_on DATE)""");
            st.executeUpdate("INSERT INTO Course VALUES ('CS301', 'Java Programming', 4, 15000.00, '2026-07-01'),"
                    + " ('CS302', 'Database Systems', 3, 12000.00, '2026-07-01')");

            // ---------------- DatabaseMetaData ----------------
            DatabaseMetaData db = con.getMetaData();
            System.out.println("=== DatabaseMetaData ===");
            System.out.println("  Database product name : " + db.getDatabaseProductName());
            System.out.println("  Database version      : " + db.getDatabaseProductVersion());
            System.out.println("  JDBC driver name      : " + db.getDriverName());
            System.out.println("  JDBC driver version   : " + db.getDriverVersion());
            System.out.println("  JDBC spec version     : " + db.getJDBCMajorVersion() + "." + db.getJDBCMinorVersion());
            System.out.println("  Connection URL        : " + db.getURL());
            System.out.println("  User name             : " + db.getUserName());
            System.out.println("  Supports transactions : " + db.supportsTransactions());
            System.out.println("  Supports batch updates: " + db.supportsBatchUpdates());

            System.out.println("\n  User tables in schema PUBLIC:");
            try (ResultSet tables = db.getTables(null, "PUBLIC", "%", new String[]{"TABLE"})) {
                while (tables.next()) {
                    System.out.println("    - " + tables.getString("TABLE_NAME"));
                }
            }

            System.out.println("\n  Columns of table COURSE (from DatabaseMetaData.getColumns):");
            try (ResultSet cols = db.getColumns(null, "PUBLIC", "COURSE", "%")) {
                while (cols.next()) {
                    System.out.printf("    %-9s %-18s size=%-4d nullable=%s%n",
                            cols.getString("COLUMN_NAME"), cols.getString("TYPE_NAME"),
                            cols.getInt("COLUMN_SIZE"), cols.getString("IS_NULLABLE"));
                }
            }
            try (ResultSet pk = db.getPrimaryKeys(null, "PUBLIC", "COURSE")) {
                while (pk.next()) System.out.println("  Primary key of COURSE : " + pk.getString("COLUMN_NAME"));
            }

            // ---------------- ResultSetMetaData ----------------
            System.out.println("\n=== ResultSetMetaData for: SELECT * FROM Course ===");
            try (ResultSet rs = st.executeQuery("SELECT * FROM Course")) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                System.out.println("  Column count : " + n);
                System.out.println("  Table name   : " + md.getTableName(1) + " (schema " + md.getSchemaName(1) + ")\n");
                System.out.printf("  %-3s %-9s %-18s %-24s %-9s %-8s%n",
                        "#", "NAME", "SQL TYPE", "JAVA CLASS", "PRECISION", "NULLABLE");
                for (int i = 1; i <= n; i++) {
                    System.out.printf("  %-3d %-9s %-18s %-24s %-9d %-8s%n",
                            i, md.getColumnName(i), md.getColumnTypeName(i), md.getColumnClassName(i),
                            md.getPrecision(i),
                            md.isNullable(i) == ResultSetMetaData.columnNoNulls ? "NO" : "YES");
                }

                // Generic printing: works for ANY query, because it only uses metadata
                System.out.println("\n  Generic table printer driven by metadata:");
                StringBuilder header = new StringBuilder("  ");
                for (int i = 1; i <= n; i++) header.append(String.format("%-18s", md.getColumnLabel(i)));
                System.out.println(header);
                while (rs.next()) {
                    StringBuilder row = new StringBuilder("  ");
                    for (int i = 1; i <= n; i++) row.append(String.format("%-18s", rs.getObject(i)));
                    System.out.println(row);
                }
            }
        }
    }
}
