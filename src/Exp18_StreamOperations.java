import java.util.*;
import java.util.stream.*;

/**
 * Experiment 18: Stream API - intermediate and terminal operations.
 * Intermediate (lazy, return a Stream): filter, map, sorted, distinct, limit, skip
 * Terminal (produce a result)        : count, min, max, findFirst, anyMatch, reduce, collect, forEach
 */
public class Exp18_StreamOperations {

    record Employee(String name, String dept, double salary) {}

    public static void main(String[] args) {
        List<Integer> nums = List.of(42, 7, 19, 42, 88, 3, 19, 56, 71, 7, 64, 25);
        System.out.println("Source list: " + nums);

        System.out.println("\n=== Intermediate operations ===");
        System.out.println("  filter(even)        : " + nums.stream().filter(n -> n % 2 == 0).toList());
        System.out.println("  map(n * n)          : " + nums.stream().map(n -> n * n).toList());
        System.out.println("  distinct()          : " + nums.stream().distinct().toList());
        System.out.println("  sorted()            : " + nums.stream().sorted().toList());
        System.out.println("  sorted(reverse)     : " + nums.stream().sorted(Comparator.reverseOrder()).toList());
        System.out.println("  limit(4)            : " + nums.stream().limit(4).toList());
        System.out.println("  skip(8)             : " + nums.stream().skip(8).toList());
        System.out.println("  distinct+sorted+skip(2)+limit(3) : "
                + nums.stream().distinct().sorted().skip(2).limit(3).toList());

        System.out.println("\n=== Terminal operations ===");
        System.out.println("  count()             : " + nums.stream().count());
        System.out.println("  count(> 50)         : " + nums.stream().filter(n -> n > 50).count());
        System.out.println("  min()               : " + nums.stream().min(Integer::compare).orElseThrow());
        System.out.println("  max()               : " + nums.stream().max(Integer::compare).orElseThrow());
        System.out.println("  findFirst(> 60)     : " + nums.stream().filter(n -> n > 60).findFirst().orElse(-1));
        System.out.println("  findFirst(> 100)    : " + nums.stream().filter(n -> n > 100).findFirst()
                .map(String::valueOf).orElse("Optional.empty -> none"));
        System.out.println("  anyMatch(> 80)      : " + nums.stream().anyMatch(n -> n > 80));
        System.out.println("  allMatch(> 0)       : " + nums.stream().allMatch(n -> n > 0));
        System.out.println("  noneMatch(< 0)      : " + nums.stream().noneMatch(n -> n < 0));
        System.out.println("  reduce(sum)         : " + nums.stream().reduce(0, Integer::sum));
        System.out.println("  reduce(product 1..6): " + IntStream.rangeClosed(1, 6).reduce(1, (a, b) -> a * b));
        System.out.println("  reduce(max)         : " + nums.stream().reduce(Integer::max).orElseThrow());

        System.out.println("\n=== Stream vs conventional loop: sum of squares of distinct odd numbers ===");
        // Conventional loop
        Set<Integer> seen = new HashSet<>();
        int loopSum = 0;
        for (int n : nums) {
            if (n % 2 != 0 && seen.add(n)) {
                loopSum += n * n;
            }
        }
        // Stream pipeline
        int streamSum = nums.stream()
                .filter(n -> n % 2 != 0)
                .distinct()
                .mapToInt(n -> n * n)
                .sum();
        System.out.println("  loop   result = " + loopSum + "  (needs a HashSet, an if and a mutable sum)");
        System.out.println("  stream result = " + streamSum + "  (filter -> distinct -> map -> sum, no mutable state)");

        System.out.println("\n=== Lazy evaluation: intermediate ops run only when a terminal op is called ===");
        Stream<Integer> pipeline = nums.stream()
                .filter(n -> { System.out.print(" filter(" + n + ")"); return n > 80; });
        System.out.println("  pipeline built (filter n > 80), nothing printed yet. Now calling findFirst():");
        System.out.print(" ");
        int first = pipeline.findFirst().orElseThrow();
        System.out.println("\n  result = " + first + " -> stopped at the first match; 71, 7, 64, 25 were never examined");

        System.out.println("\n=== Same operations on Employee objects ===");
        List<Employee> emps = List.of(
                new Employee("Asha", "IT", 72000), new Employee("Ravi", "HR", 45000),
                new Employee("Meera", "IT", 88000), new Employee("Kabir", "Finance", 61000),
                new Employee("Zoya", "IT", 54000), new Employee("Arjun", "Finance", 93000));
        System.out.println("  top 3 earners       : " + emps.stream()
                .sorted(Comparator.comparingDouble(Employee::salary).reversed()).limit(3).map(Employee::name).toList());
        System.out.println("  departments         : " + emps.stream().map(Employee::dept).distinct().sorted().toList());
        System.out.println("  lowest paid         : " + emps.stream().min(Comparator.comparingDouble(Employee::salary))
                .map(Employee::name).orElse("-"));
        System.out.println("  total IT payroll    : " + emps.stream().filter(e -> e.dept().equals("IT"))
                .map(Employee::salary).reduce(0.0, Double::sum));
        System.out.println("  anyone in HR > 50k? : " + emps.stream()
                .anyMatch(e -> e.dept().equals("HR") && e.salary() > 50000));
    }
}
