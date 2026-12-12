import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Experiment 14: ResultSet processing and Java object mapping.
 * Each row of SELECT is read with typed getters (getInt, getString, getDouble, getDate, getBoolean)
 * and turned into a Student object; the objects are stored in an ArrayList and displayed.
 */
public class Exp14_ResultSetMapping {

    static final String URL = "jdbc:h2:./data/labdb";

    static class Student {
        private final int id;
        private final String name;
        private final String course;
        private final double marks;
        private final Date admissionDate;
        private final boolean scholarship;

        Student(int id, String name, String course, double marks, Date admissionDate, boolean scholarship) {
            this.id = id;
            this.name = name;
            this.course = course;
            this.marks = marks;
            this.admissionDate = admissionDate;
            this.scholarship = scholarship;
        }

        double getMarks() { return marks; }
        String getName()  { return name; }

        String grade() {
            return marks >= 90 ? "A+" : marks >= 75 ? "A" : marks >= 60 ? "B" : marks >= 40 ? "C" : "F";
        }

        @Override public String toString() {
            return String.format("Student{id=%d, name=%-6s, course=%-10s, marks=%5.1f, grade=%-2s, admitted=%s, scholarship=%b}",
                    id, name, course, marks, grade(), admissionDate, scholarship);
        }
    }

    /** Maps the current ResultSet row to a Student object (row mapper). */
    static Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("course"),
                rs.getDouble("marks"),
                rs.getDate("admission_date"),
                rs.getBoolean("scholarship"));
    }

    public static void main(String[] args) throws SQLException {
        List<Student> students = new ArrayList<>();

        try (Connection con = DriverManager.getConnection(URL, "sa", "");
             Statement st = con.createStatement()) {

            st.executeUpdate("DROP TABLE IF EXISTS StudentRecord");
            st.executeUpdate("""
                    CREATE TABLE StudentRecord (
                        id INT PRIMARY KEY, name VARCHAR(50), course VARCHAR(30), marks DOUBLE,
                        admission_date DATE, scholarship BOOLEAN)""");
            st.executeUpdate("""
                    INSERT INTO StudentRecord VALUES
                      (1, 'Asha',  'B.Tech CSE', 86.5, '2024-07-15', TRUE),
                      (2, 'Ravi',  'BCA',        58.0, '2024-07-20', FALSE),
                      (3, 'Meera', 'B.Tech CSE', 93.0, '2023-08-01', TRUE),
                      (4, 'Kabir', 'MCA',        71.5, '2025-01-10', FALSE),
                      (5, 'Zoya',  'BCA',        37.0, '2024-07-22', FALSE)""");

            try (ResultSet rs = st.executeQuery("SELECT * FROM StudentRecord ORDER BY id")) {
                while (rs.next()) {                       // cursor starts before the first row
                    students.add(mapRow(rs));             // one object per row
                }
            }
        }   // connection closed here; data now lives in Java objects

        System.out.println("Mapped " + students.size() + " rows into ArrayList<Student>:\n");
        students.forEach(s -> System.out.println("  " + s));

        System.out.println("\nWorking with the collection (no further database access):");
        double avg = students.stream().mapToDouble(Student::getMarks).average().orElse(0);
        Student top = students.stream().max(Comparator.comparingDouble(Student::getMarks)).orElseThrow();
        System.out.printf("  Average marks : %.2f%n", avg);
        System.out.println("  Topper        : " + top.getName() + " (" + top.getMarks() + ")");
        System.out.println("  Above average : " + students.stream().filter(s -> s.getMarks() > avg)
                .map(Student::getName).toList());
        System.out.println("  Failed (<40)  : " + students.stream().filter(s -> s.getMarks() < 40)
                .map(Student::getName).toList());
    }
}
