import java.sql.*;

/**
 * Experiment 10: JDBC connection and basic Statement execution.
 * Creates table Student(id, name, course, marks), inserts rows with Statement,
 * reads them back with SELECT, and closes every resource with try-with-resources.
 *
 * Database: H2 (lib/h2.jar), stored in data/labdb.mv.db - no server needed.
 * For MySQL use: jdbc:mysql://localhost:3306/labdb with your user/password and the MySQL driver jar.
 */
public class Exp10_JdbcBasics {

    static final String URL = "jdbc:h2:./data/labdb";
    static final String USER = "sa";
    static final String PASSWORD = "";

    public static void main(String[] args) {
        // Connection and Statement are closed automatically at the end of this block (reverse order)
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement st = con.createStatement()) {

            System.out.println("Step 1: Connected -> " + con.getMetaData().getURL()
                    + "  (autoCommit=" + con.getAutoCommit() + ")");

            st.executeUpdate("DROP TABLE IF EXISTS Student");
            st.executeUpdate("""
                    CREATE TABLE Student (
                        id     INT PRIMARY KEY,
                        name   VARCHAR(50) NOT NULL,
                        course VARCHAR(30),
                        marks  DOUBLE
                    )""");
            System.out.println("Step 2: Table Student created");

            String[] inserts = {
                    "INSERT INTO Student VALUES (1, 'Asha',  'B.Tech CSE', 86.5)",
                    "INSERT INTO Student VALUES (2, 'Ravi',  'BCA',        72.0)",
                    "INSERT INTO Student VALUES (3, 'Meera', 'B.Tech CSE', 91.0)",
                    "INSERT INTO Student VALUES (4, 'Kabir', 'MCA',        64.5)",
                    "INSERT INTO Student VALUES (5, 'Zoya',  'BCA',        79.0)"
            };
            int total = 0;
            for (String sql : inserts) total += st.executeUpdate(sql);
            System.out.println("Step 3: Inserted " + total + " rows using Statement.executeUpdate()");

            System.out.println("Step 4: SELECT * FROM Student\n");
            try (ResultSet rs = st.executeQuery("SELECT id, name, course, marks FROM Student ORDER BY id")) {
                System.out.printf("  %-4s %-8s %-12s %6s%n", "ID", "NAME", "COURSE", "MARKS");
                System.out.println("  " + "-".repeat(33));
                while (rs.next()) {
                    System.out.printf("  %-4d %-8s %-12s %6.1f%n",
                            rs.getInt("id"), rs.getString("name"), rs.getString("course"), rs.getDouble("marks"));
                }
            }

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*), AVG(marks) FROM Student")) {
                rs.next();
                System.out.printf("%n  Records: %d, average marks: %.2f%n", rs.getInt(1), rs.getDouble(2));
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        System.out.println("\nStep 5: ResultSet, Statement and Connection closed by try-with-resources");
    }
}
