import java.util.*;

/**
 * Experiment 1: Collections Revisit - Integrated Record Manager
 * ArrayList  -> stores the student records in insertion order
 * HashSet    -> keeps roll numbers unique (rejects duplicates)
 * HashMap    -> rollNo -> Student, for fast ID-based search
 * Comparator -> sorts students by marks
 */
public class Exp01_RecordManager {

    static class Student {
        private final int rollNo;
        private String name;
        private double marks;

        Student(int rollNo, String name, double marks) {
            this.rollNo = rollNo;
            this.name = name;
            this.marks = marks;
        }
        int getRollNo()   { return rollNo; }
        String getName()  { return name; }
        double getMarks() { return marks; }
        void setName(String name)    { this.name = name; }
        void setMarks(double marks)  { this.marks = marks; }

        @Override public String toString() {
            return String.format("%-6d %-10s %6.1f", rollNo, name, marks);
        }
    }

    static class RecordManager {
        private final List<Student> students = new ArrayList<>();
        private final Set<Integer> rollNos = new HashSet<>();
        private final Map<Integer, Student> byRoll = new HashMap<>();

        boolean add(Student s) {
            if (!rollNos.add(s.getRollNo())) {          // add() returns false if already present
                System.out.println("  ADD FAILED : roll no " + s.getRollNo() + " already exists");
                return false;
            }
            students.add(s);
            byRoll.put(s.getRollNo(), s);
            System.out.println("  ADDED      : " + s.getName() + " (" + s.getRollNo() + ")");
            return true;
        }

        void display(String title) {
            if (!title.isEmpty()) System.out.println(title);
            System.out.println("  ROLL   NAME        MARKS");
            for (Student s : students) System.out.println("  " + s);
            System.out.println("  Total records: " + students.size() + " | unique roll nos in HashSet: " + rollNos.size());
        }

        Student search(int rollNo) {
            return byRoll.get(rollNo);                   // O(1) lookup instead of scanning the list
        }

        boolean update(int rollNo, String newName, double newMarks) {
            Student s = byRoll.get(rollNo);
            if (s == null) return false;
            s.setName(newName);                          // same object is in the list and the map
            s.setMarks(newMarks);
            return true;
        }

        boolean delete(int rollNo) {
            Student s = byRoll.remove(rollNo);
            if (s == null) return false;
            students.remove(s);
            rollNos.remove(rollNo);
            return true;
        }

        void sortByMarks(boolean descending) {
            Comparator<Student> byMarks = Comparator.comparingDouble(Student::getMarks);
            if (descending) byMarks = byMarks.reversed();
            students.sort(byMarks.thenComparing(Student::getName));   // tie-break on name
        }
    }

    public static void main(String[] args) {
        RecordManager rm = new RecordManager();

        System.out.println("=== ADD ===");
        rm.add(new Student(101, "Asha", 82.5));
        rm.add(new Student(102, "Ravi", 67.0));
        rm.add(new Student(103, "Meera", 91.0));
        rm.add(new Student(104, "Kabir", 74.5));
        rm.add(new Student(105, "Zoya", 67.0));
        rm.add(new Student(102, "Duplicate", 50.0));      // rejected by HashSet

        System.out.println();
        rm.display("=== DISPLAY (insertion order - ArrayList) ===");

        System.out.println("\n=== SEARCH (HashMap) ===");
        for (int roll : new int[]{103, 999}) {
            Student s = rm.search(roll);
            System.out.println("  search(" + roll + ") -> " + (s == null ? "not found" : s));
        }

        System.out.println("\n=== UPDATE ===");
        System.out.println("  update(102) -> " + rm.update(102, "Ravi Kumar", 72.0));
        System.out.println("  update(999) -> " + rm.update(999, "Nobody", 0));
        System.out.println("  after update: " + rm.search(102));

        System.out.println("\n=== DELETE ===");
        System.out.println("  delete(104) -> " + rm.delete(104));
        System.out.println("  delete(104) again -> " + rm.delete(104));
        rm.display("  After delete:");

        System.out.println("\n=== SORT BY MARKS (ascending, Comparator) ===");
        rm.sortByMarks(false);
        rm.display("");
        System.out.println("\n=== SORT BY MARKS (descending, Comparator.reversed()) ===");
        rm.sortByMarks(true);
        rm.display("");

        System.out.println("\nRoll 104 can be added again after deletion:");
        rm.add(new Student(104, "Kabir", 74.5));
    }
}
