import java.sql.*;
import java.util.Scanner;

/**
 * Experiment 13: Menu-driven JDBC CRUD application for Employee records.
 * 1-Add  2-Display All  3-Search by ID  4-Update  5-Delete  6-Exit
 * Data is stored in the H2 database file data/labdb, so it persists between runs.
 */
public class Exp13_MenuCrud {

    static final String URL = "jdbc:h2:./data/labdb";
    static final Scanner in = new Scanner(System.in);

    static String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) return "6";                // end of input -> exit
        String line = in.nextLine().trim();
        if (System.console() == null) System.out.println(line);   // echo when input is redirected
        return line;
    }

    static int askInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(ask(prompt)); }
            catch (NumberFormatException e) { System.out.println("  Invalid number, try again."); }
        }
    }

    static double askDouble(String prompt) {
        while (true) {
            try { return Double.parseDouble(ask(prompt)); }
            catch (NumberFormatException e) { System.out.println("  Invalid amount, try again."); }
        }
    }

    // ---------------- CRUD operations ----------------
    static void add(Connection con) throws SQLException {
        int id = askInt("  Employee ID : ");
        String name = ask("  Name        : ");
        String dept = ask("  Department  : ");
        double salary = askDouble("  Salary      : ");
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Employee(id, name, dept, salary) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, dept);
            ps.setDouble(4, salary);
            ps.executeUpdate();
            System.out.println("  >> Employee added.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("  >> ID " + id + " already exists. Not added.");
        }
    }

    static void displayAll(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Employee ORDER BY id")) {
            System.out.printf("  %-5s %-12s %-10s %10s%n", "ID", "NAME", "DEPT", "SALARY");
            System.out.println("  " + "-".repeat(40));
            int n = 0;
            while (rs.next()) {
                System.out.printf("  %-5d %-12s %-10s %10.2f%n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("dept"), rs.getDouble("salary"));
                n++;
            }
            System.out.println(n == 0 ? "  (no records)" : "  " + n + " record(s)");
        }
    }

    static void search(Connection con) throws SQLException {
        int id = askInt("  Enter ID to search: ");
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM Employee WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.printf("  >> Found: %d | %s | %s | %.2f%n",
                            rs.getInt("id"), rs.getString("name"), rs.getString("dept"), rs.getDouble("salary"));
                } else {
                    System.out.println("  >> No employee with ID " + id);
                }
            }
        }
    }

    static void update(Connection con) throws SQLException {
        int id = askInt("  Enter ID to update: ");
        String dept = ask("  New department : ");
        double salary = askDouble("  New salary     : ");
        try (PreparedStatement ps = con.prepareStatement("UPDATE Employee SET dept = ?, salary = ? WHERE id = ?")) {
            ps.setString(1, dept);
            ps.setDouble(2, salary);
            ps.setInt(3, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "  >> Employee updated." : "  >> No employee with ID " + id);
        }
    }

    static void delete(Connection con) throws SQLException {
        int id = askInt("  Enter ID to delete: ");
        String confirm = ask("  Are you sure? (y/n): ");
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("  >> Delete cancelled.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM Employee WHERE id = ?")) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "  >> Employee deleted." : "  >> No employee with ID " + id);
        }
    }

    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(URL, "sa", "")) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS Employee(id INT PRIMARY KEY, name VARCHAR(50) NOT NULL,"
                        + " dept VARCHAR(30), salary DOUBLE CHECK (salary >= 0))");
            }
            while (true) {
                System.out.println("\n===== EMPLOYEE MANAGEMENT =====");
                System.out.println("1-Add  2-Display All  3-Search by ID  4-Update  5-Delete  6-Exit");
                String choice = ask("Enter choice: ");
                try {
                    switch (choice) {
                        case "1" -> add(con);
                        case "2" -> displayAll(con);
                        case "3" -> search(con);
                        case "4" -> update(con);
                        case "5" -> delete(con);
                        case "6" -> {
                            System.out.println("Goodbye!");
                            return;
                        }
                        default -> System.out.println("  Invalid choice. Enter 1-6.");
                    }
                } catch (SQLException e) {
                    System.out.println("  >> Database error: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println("Cannot connect: " + e.getMessage());
        }
    }
}
