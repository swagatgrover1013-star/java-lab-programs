import java.sql.*;
import java.util.Scanner;

/**
 * Experiment 11: JDBC executeQuery() and executeUpdate() with user input.
 *  executeUpdate() -> INSERT / UPDATE / DELETE, returns the number of affected rows (int)
 *  executeQuery()  -> SELECT, returns a ResultSet
 * User values are bound with PreparedStatement (safe), which has the same two methods.
 */
public class Exp11_ExecuteQueryUpdate {

    static final String URL = "jdbc:h2:./data/labdb";
    static final Scanner in = new Scanner(System.in);

    /** Prints a prompt and reads one line. Echoes the value when input is redirected from a file. */
    static String ask(String prompt) {
        System.out.print(prompt);
        String line = in.nextLine().trim();
        if (System.console() == null) System.out.println(line);
        return line;
    }

    static int askInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(ask(prompt)); }
            catch (NumberFormatException e) { System.out.println("  Please enter a whole number."); }
        }
    }

    static double askDouble(String prompt) {
        while (true) {
            try { return Double.parseDouble(ask(prompt)); }
            catch (NumberFormatException e) { System.out.println("  Please enter a number."); }
        }
    }

    static void showAll(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Student ORDER BY id")) {
            System.out.printf("  %-4s %-10s %-12s %6s%n", "ID", "NAME", "COURSE", "MARKS");
            int n = 0;
            while (rs.next()) {
                System.out.printf("  %-4d %-10s %-12s %6.1f%n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("course"), rs.getDouble("marks"));
                n++;
            }
            System.out.println("  (" + n + " rows returned by executeQuery)");
        }
    }

    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(URL, "sa", "")) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS Student(id INT PRIMARY KEY, name VARCHAR(50) NOT NULL,"
                        + " course VARCHAR(30), marks DOUBLE)");
            }

            System.out.println("=== INSERT ===");
            int count = askInt("How many students to add? ");
            String insertSql = "INSERT INTO Student(id, name, course, marks) VALUES (?, ?, ?, ?)";
            for (int i = 1; i <= count; i++) {
                System.out.println("Student " + i + ":");
                int id = askInt("  id     : ");
                String name = ask("  name   : ");
                String course = ask("  course : ");
                double marks = askDouble("  marks  : ");
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, id);
                    ps.setString(2, name);
                    ps.setString(3, course);
                    ps.setDouble(4, marks);
                    int rows = ps.executeUpdate();
                    System.out.println("  -> executeUpdate(INSERT) affected " + rows + " row(s)");
                } catch (SQLIntegrityConstraintViolationException e) {
                    System.out.println("  -> not inserted: id " + id + " already exists (0 rows affected)");
                }
            }
            showAll(con);

            System.out.println("\n=== UPDATE ===");
            String course = ask("Course whose marks get +5 grace: ");
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Student SET marks = LEAST(marks + 5, 100) WHERE course = ?")) {
                ps.setString(1, course);
                System.out.println("  -> executeUpdate(UPDATE) affected " + ps.executeUpdate() + " row(s)");
            }

            System.out.println("\n=== DELETE ===");
            int delId = askInt("Enter id to delete: ");
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM Student WHERE id = ?")) {
                ps.setInt(1, delId);
                int rows = ps.executeUpdate();
                System.out.println("  -> executeUpdate(DELETE) affected " + rows + " row(s)"
                        + (rows == 0 ? "  (no such id)" : ""));
            }

            System.out.println("\n=== SELECT (executeQuery) ===");
            showAll(con);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
