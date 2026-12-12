import java.sql.*;

/**
 * Experiment 12: PreparedStatement and parameterised SQL.
 * Insert, search and update Student records using ? placeholders bound with setInt/setString/setDouble,
 * then compare with SQL built by string concatenation.
 */
public class Exp12_PreparedStatement {

    static final String URL = "jdbc:h2:./data/labdb";

    static void insert(Connection con, int id, String name, String course, double marks) throws SQLException {
        String sql = "INSERT INTO Student(id, name, course, marks) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);            // parameter index starts at 1
            ps.setString(2, name);
            ps.setString(3, course);
            ps.setDouble(4, marks);
            ps.executeUpdate();
        }
        System.out.println("  inserted: " + id + ", " + name);
    }

    static void searchByName(Connection con, String name) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM Student WHERE name = ?")) {
            ps.setString(1, name);
            print(ps.executeQuery());
        }
    }

    static int updateMarks(Connection con, int id, double marks) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE Student SET marks = ? WHERE id = ?")) {
            ps.setDouble(1, marks);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    static void print(ResultSet rs) throws SQLException {
        int n = 0;
        try (rs) {
            while (rs.next()) {
                System.out.printf("    %-3d %-10s %-12s %5.1f%n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("course"), rs.getDouble("marks"));
                n++;
            }
        }
        System.out.println("    -> " + n + " row(s)");
    }

    public static void main(String[] args) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, "sa", "")) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate("DROP TABLE IF EXISTS Student");
                st.executeUpdate("CREATE TABLE Student(id INT PRIMARY KEY, name VARCHAR(50) NOT NULL,"
                        + " course VARCHAR(30), marks DOUBLE)");
            }

            System.out.println("=== 1. INSERT with PreparedStatement ===");
            insert(con, 1, "Asha", "B.Tech CSE", 86.5);
            insert(con, 2, "Ravi", "BCA", 72.0);
            insert(con, 3, "Meera", "B.Tech CSE", 91.0);
            insert(con, 4, "D'Souza", "MCA", 68.0);        // name contains an apostrophe

            System.out.println("\n=== 2. SEARCH with PreparedStatement ===");
            System.out.println("  search name = \"Meera\"");
            searchByName(con, "Meera");
            System.out.println("  search name = \"D'Souza\"  (apostrophe handled automatically)");
            searchByName(con, "D'Souza");

            System.out.println("\n=== 3. UPDATE with PreparedStatement ===");
            System.out.println("  updateMarks(2, 78.5) -> rows affected = " + updateMarks(con, 2, 78.5));
            searchByName(con, "Ravi");

            System.out.println("\n=== 4. Re-using one PreparedStatement (compiled once, run many times) ===");
            try (PreparedStatement ps = con.prepareStatement("SELECT name, marks FROM Student WHERE id = ?")) {
                for (int id = 1; id <= 3; id++) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) System.out.println("    id " + id + " -> " + rs.getString(1) + " " + rs.getDouble(2));
                    }
                }
            }

            System.out.println("\n=== 5. COMPARISON: string concatenation vs PreparedStatement ===");
            try (Statement st = con.createStatement()) {
                String name = "D'Souza";
                String sql = "SELECT * FROM Student WHERE name = '" + name + "'";
                System.out.println("  (a) concatenated SQL: " + sql);
                try {
                    print(st.executeQuery(sql));
                } catch (SQLException e) {
                    System.out.println("    -> FAILS with syntax error (the quote in the name breaks the SQL)");
                }

                String attack = "nobody' OR '1'='1";
                sql = "SELECT * FROM Student WHERE name = '" + attack + "'";
                System.out.println("\n  (b) SQL injection input: " + attack);
                System.out.println("      concatenated SQL : " + sql);
                System.out.println("      Statement result :");
                print(st.executeQuery(sql));
                System.out.println("      ^ every row leaked, because OR '1'='1' is always true");
                System.out.println("      PreparedStatement result (same input):");
                searchByName(con, attack);
                System.out.println("      ^ the whole input is treated as a name value, not as SQL");
            }

            System.out.println("""

                      Summary
                      Concatenation     : unsafe (SQL injection), breaks on quotes, re-parsed every time,
                                          needs manual quoting/formatting of values
                      PreparedStatement : values sent separately from SQL, injection-proof, type-safe
                                          setters, precompiled and reusable, cleaner code""");
        }
    }
}
