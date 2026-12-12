import java.util.*;
import java.util.stream.*;

/**
 * Experiment 19: Collectors and stream-based analytics.
 * Reports on Student records using toList, toSet, joining, groupingBy, partitioningBy,
 * counting and summarizingDouble.
 */
public class Exp19_CollectorsAnalytics {

    record Student(int roll, String name, String course, String city, double marks) {
        boolean passed() { return marks >= 40; }
    }

    static final List<Student> STUDENTS = List.of(
            new Student(1, "Asha",  "CSE", "Delhi",   86.5),
            new Student(2, "Ravi",  "ECE", "Mumbai",  38.0),
            new Student(3, "Meera", "CSE", "Pune",    93.0),
            new Student(4, "Kabir", "ME",  "Delhi",   71.5),
            new Student(5, "Zoya",  "ECE", "Pune",    64.0),
            new Student(6, "Arjun", "CSE", "Mumbai",  35.5),
            new Student(7, "Nisha", "ME",  "Delhi",   79.0),
            new Student(8, "Dev",   "ECE", "Delhi",   55.0),
            new Student(9, "Tara",  "CSE", "Pune",    68.0));

    public static void main(String[] args) {
        System.out.println("Total students: " + STUDENTS.size() + "\n");

        // toList
        List<String> toppers = STUDENTS.stream().filter(s -> s.marks() >= 75)
                .map(Student::name).collect(Collectors.toList());
        System.out.println("1. toList()   - students with 75+ marks : " + toppers);

        // toSet
        Set<String> cities = STUDENTS.stream().map(Student::city).collect(Collectors.toSet());
        System.out.println("2. toSet()    - unique cities           : " + new TreeSet<>(cities));

        // joining
        String names = STUDENTS.stream().map(Student::name).sorted()
                .collect(Collectors.joining(", ", "[", "]"));
        System.out.println("3. joining()  - all names (sorted)      : " + names);

        // groupingBy -> group-wise records
        System.out.println("\n4. groupingBy(course) - group-wise records:");
        Map<String, List<Student>> byCourse = STUDENTS.stream()
                .collect(Collectors.groupingBy(Student::course, TreeMap::new, Collectors.toList()));
        byCourse.forEach((course, list) -> {
            System.out.println("   " + course + ":");
            list.forEach(s -> System.out.printf("      %d %-6s %-7s %5.1f%n", s.roll(), s.name(), s.city(), s.marks()));
        });

        // counting
        Map<String, Long> countByCourse = STUDENTS.stream()
                .collect(Collectors.groupingBy(Student::course, TreeMap::new, Collectors.counting()));
        Map<String, Long> countByCity = STUDENTS.stream()
                .collect(Collectors.groupingBy(Student::city, TreeMap::new, Collectors.counting()));
        System.out.println("\n5. counting() - students per course : " + countByCourse);
        System.out.println("               students per city   : " + countByCity);

        // partitioningBy -> pass / fail
        Map<Boolean, List<String>> passFail = STUDENTS.stream().collect(Collectors.partitioningBy(
                Student::passed, Collectors.mapping(Student::name, Collectors.toList())));
        Map<Boolean, Long> passFailCount = STUDENTS.stream()
                .collect(Collectors.partitioningBy(Student::passed, Collectors.counting()));
        System.out.println("\n6. partitioningBy(marks >= 40):");
        System.out.println("      PASS (" + passFailCount.get(true) + ") : " + passFail.get(true));
        System.out.println("      FAIL (" + passFailCount.get(false) + ") : " + passFail.get(false));

        // summarizingDouble -> count, avg, min, max, sum in one pass
        DoubleSummaryStatistics all = STUDENTS.stream().collect(Collectors.summarizingDouble(Student::marks));
        System.out.println("\n7. summarizingDouble(marks) - whole class:");
        System.out.printf("      count=%d  average=%.2f  min=%.1f  max=%.1f  sum=%.1f%n",
                all.getCount(), all.getAverage(), all.getMin(), all.getMax(), all.getSum());

        System.out.println("\n8. groupingBy + summarizingDouble - course-wise report:");
        Map<String, DoubleSummaryStatistics> statsByCourse = STUDENTS.stream().collect(
                Collectors.groupingBy(Student::course, TreeMap::new, Collectors.summarizingDouble(Student::marks)));
        System.out.printf("      %-6s %5s %8s %6s %6s%n", "COURSE", "COUNT", "AVERAGE", "MIN", "MAX");
        statsByCourse.forEach((c, st) -> System.out.printf("      %-6s %5d %8.2f %6.1f %6.1f%n",
                c, st.getCount(), st.getAverage(), st.getMin(), st.getMax()));

        System.out.println("\n9. More analytics:");
        Map<String, Optional<Student>> topperPerCourse = STUDENTS.stream().collect(Collectors.groupingBy(
                Student::course, TreeMap::new, Collectors.maxBy(Comparator.comparingDouble(Student::marks))));
        topperPerCourse.forEach((c, s) -> System.out.println("      topper in " + c + " : "
                + s.map(x -> x.name() + " (" + x.marks() + ")").orElse("-")));

        Map<String, Map<Boolean, Long>> passFailPerCourse = STUDENTS.stream().collect(Collectors.groupingBy(
                Student::course, TreeMap::new, Collectors.partitioningBy(Student::passed, Collectors.counting())));
        passFailPerCourse.forEach((c, m) -> System.out.println("      " + c + " pass=" + m.get(true) + " fail=" + m.get(false)));

        Map<String, String> gradeBands = STUDENTS.stream().collect(Collectors.groupingBy(
                s -> s.marks() >= 85 ? "A (85+)" : s.marks() >= 60 ? "B (60-84)" : s.marks() >= 40 ? "C (40-59)" : "F (<40)",
                TreeMap::new, Collectors.mapping(Student::name, Collectors.joining(", "))));
        System.out.println("      grade bands: " + gradeBands);
    }
}
