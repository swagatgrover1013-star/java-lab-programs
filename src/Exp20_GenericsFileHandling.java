import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Experiment 20: Introductory generics and file handling with collections.
 * Part A: generic Box<T> and Repository<T> used with String, Integer and Student.
 * Part B: read data/students.csv with BufferedReader, validate and parse each line into an
 *         ArrayList<Student>, search and update a record, and write the result to
 *         data/students_updated.csv with BufferedWriter (all with try-with-resources).
 */
public class Exp20_GenericsFileHandling {

    // ---------------- Part A: Generics ----------------
    /** A box that holds exactly one value of any type T. */
    static class Box<T> {
        private T value;
        void store(T value) { this.value = value; }
        T get()             { return value; }
        boolean isEmpty()   { return value == null; }
        @Override public String toString() { return "Box[" + value + "]"; }
    }

    /** A simple in-memory repository for any type T. */
    static class Repository<T> {
        private final List<T> items = new ArrayList<>();
        void store(T item)  { items.add(item); }
        T get(int index)    { return items.get(index); }
        int size()          { return items.size(); }
        List<T> getAll()    { return Collections.unmodifiableList(items); }
    }

    /** Generic method with a bounded type: works for any list of numbers. */
    static <N extends Number> double average(List<N> numbers) {
        double sum = 0;
        for (N n : numbers) sum += n.doubleValue();
        return numbers.isEmpty() ? 0 : sum / numbers.size();
    }

    static class Student {
        final int roll;
        final String name;
        final String course;
        double marks;

        Student(int roll, String name, String course, double marks) {
            this.roll = roll; this.name = name; this.course = course; this.marks = marks;
        }
        String toCsv() { return roll + "," + name + "," + course + "," + marks; }
        @Override public String toString() {
            return String.format("Student{%d, %s, %s, %.1f}", roll, name, course, marks);
        }
    }

    static void partA() {
        System.out.println("=== Part A: Generics ===");
        Box<String> textBox = new Box<>();
        textBox.store("Hello Generics");
        String s = textBox.get();                         // no cast needed
        System.out.println("  Box<String>  : " + textBox + " -> length " + s.length());

        Box<Integer> numBox = new Box<>();
        numBox.store(42);
        int n = numBox.get();                             // auto-unboxing, type-safe
        System.out.println("  Box<Integer> : " + numBox + " -> doubled " + (n * 2));

        Box<Student> studentBox = new Box<>();
        System.out.println("  Box<Student> empty? " + studentBox.isEmpty());
        studentBox.store(new Student(1, "Asha", "CSE", 86.5));
        System.out.println("  Box<Student> : " + studentBox + " -> name " + studentBox.get().name);
        // numBox.store("text");   // compile-time error: incompatible types (type safety)

        Repository<String> cityRepo = new Repository<>();
        cityRepo.store("Delhi");
        cityRepo.store("Pune");
        Repository<Integer> marksRepo = new Repository<>();
        for (int m : new int[]{78, 91, 66}) marksRepo.store(m);
        Repository<Student> studentRepo = new Repository<>();
        studentRepo.store(new Student(2, "Ravi", "ECE", 72));
        studentRepo.store(new Student(3, "Meera", "CSE", 93));

        System.out.println("  Repository<String>  : " + cityRepo.getAll() + ", get(1) = " + cityRepo.get(1));
        System.out.println("  Repository<Integer> : " + marksRepo.getAll() + ", average = "
                + String.format("%.2f", average(marksRepo.getAll())));
        System.out.println("  Repository<Student> : size " + studentRepo.size() + ", get(0) = " + studentRepo.get(0));
        System.out.println("  Generic method average(List<Double>) = " + average(List.of(2.5, 3.5, 6.0)));
    }

    // ---------------- Part B: File handling ----------------
    static List<Student> readStudents(Path file) throws IOException {
        List<Student> list = new ArrayList<>();
        Set<Integer> rolls = new HashSet<>();
        System.out.println("  Reading " + file);
        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line = br.readLine();                  // skip header
            int lineNo = 1;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] p = line.split(",", -1);
                String error = null;
                if (p.length != 4) {
                    error = "expected 4 fields, found " + p.length;
                } else {
                    try {
                        int roll = Integer.parseInt(p[0].trim());
                        String name = p[1].trim();
                        String course = p[2].trim();
                        double marks = Double.parseDouble(p[3].trim());
                        if (name.isEmpty()) error = "name is empty";
                        else if (marks < 0 || marks > 100) error = "marks " + marks + " out of range 0-100";
                        else if (!rolls.add(roll)) error = "duplicate roll no " + roll;
                        else list.add(new Student(roll, name, course, marks));
                    } catch (NumberFormatException e) {
                        error = "not a number (" + e.getMessage() + ")";
                    }
                }
                if (error != null) System.out.println("    line " + lineNo + " SKIPPED: \"" + line + "\" -> " + error);
            }
        }
        return list;
    }

    static void writeStudents(Path file, List<Student> list) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            bw.write("roll,name,course,marks");
            bw.newLine();
            for (Student s : list) {
                bw.write(s.toCsv());
                bw.newLine();
            }
        }
    }

    static void partB() throws IOException {
        System.out.println("\n=== Part B: File handling + collections ===");
        Path in = Paths.get("data", "students.csv");
        Path out = Paths.get("data", "students_updated.csv");
        if (!Files.exists(in)) {                          // create a sample file if missing
            Files.createDirectories(in.getParent());
            Files.write(in, List.of("roll,name,course,marks", "1,Asha,CSE,86.5", "2,Ravi,ECE,abc",
                    "3,Meera,CSE,93", "4,Kabir,ME,71.5", "3,Duplicate,CSE,50", "5,Zoya,ECE,64", "6,,ME,70",
                    "7,Dev,ECE,120", "8,Nisha,ME", "9,Tara,CSE,68"));
        }

        List<Student> students = readStudents(in);
        System.out.println("  Valid records loaded into ArrayList: " + students.size());
        students.forEach(st -> System.out.println("    " + st));

        // search
        int searchRoll = 4;
        Optional<Student> found = students.stream().filter(st -> st.roll == searchRoll).findFirst();
        System.out.println("\n  Search roll " + searchRoll + " -> " + found.map(Student::toString).orElse("not found"));

        // update: grace marks for one student, and +2 for everyone in CSE (max 100)
        found.ifPresent(st -> st.marks = Math.min(100, st.marks + 5));
        System.out.println("  Updated roll " + searchRoll + " (+5 grace) -> " + found.orElseThrow());
        students.stream().filter(st -> st.course.equals("CSE")).forEach(st -> st.marks = Math.min(100, st.marks + 2));
        System.out.println("  Added +2 to every CSE student");

        writeStudents(out, students);
        System.out.println("\n  Written " + students.size() + " records to " + out + ". File contents:");
        try (BufferedReader br = Files.newBufferedReader(out)) {
            br.lines().forEach(l -> System.out.println("    " + l));
        }
    }

    public static void main(String[] args) {
        partA();
        try {
            partB();
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}
