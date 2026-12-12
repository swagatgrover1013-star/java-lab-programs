import java.util.*;
import java.util.function.*;

/**
 * Experiment 17: Lambda expressions and functional interfaces.
 * Sort Employees with an anonymous Comparator and then with a lambda; use Predicate, Function,
 * Consumer and Supplier to filter, transform, display and generate data; use method references.
 */
public class Exp17_LambdaFunctional {

    static class Employee {
        private final int id;
        private final String name;
        private final String dept;
        private final double salary;

        Employee(int id, String name, String dept, double salary) {
            this.id = id; this.name = name; this.dept = dept; this.salary = salary;
        }
        int getId()          { return id; }
        String getName()     { return name; }
        String getDept()     { return dept; }
        double getSalary()   { return salary; }

        static int compareByName(Employee a, Employee b) { return a.name.compareTo(b.name); }

        @Override public String toString() {
            return String.format("%-3d %-7s %-8s %9.0f", id, name, dept, salary);
        }
    }

    static List<Employee> sample() {
        return new ArrayList<>(List.of(
                new Employee(104, "Ravi", "HR", 45000),
                new Employee(101, "Asha", "IT", 72000),
                new Employee(105, "Zoya", "IT", 54000),
                new Employee(103, "Meera", "IT", 88000),
                new Employee(102, "Kabir", "Finance", 61000),
                new Employee(106, "Arjun", "Finance", 93000)));
    }

    static void show(String title, List<Employee> list) {
        System.out.println(title);
        list.forEach(e -> System.out.println("    " + e));
    }

    public static void main(String[] args) {
        // ---------- 1. Sorting: anonymous class vs lambda ----------
        System.out.println("=== 1. Sorting ===");
        List<Employee> list1 = sample();
        Collections.sort(list1, new Comparator<Employee>() {           // anonymous inner class
            @Override
            public int compare(Employee a, Employee b) {
                return Double.compare(a.getSalary(), b.getSalary());
            }
        });
        show("  (a) anonymous Comparator - by salary ascending:", list1);

        List<Employee> list2 = sample();
        list2.sort((a, b) -> Double.compare(b.getSalary(), a.getSalary()));   // lambda: 1 line
        show("  (b) lambda Comparator - by salary descending:", list2);

        List<Employee> list3 = sample();
        list3.sort(Comparator.comparing(Employee::getDept).thenComparing(Employee::getName));
        show("  (c) method references - by dept, then name:", list3);

        List<Employee> list4 = sample();
        list4.sort(Employee::compareByName);                            // static method reference
        System.out.println("  (d) static method reference Employee::compareByName -> "
                + list4.stream().map(Employee::getName).toList());

        List<Employee> employees = sample();

        // ---------- 2. Predicate: filter ----------
        System.out.println("\n=== 2. Predicate<Employee> (filter) ===");
        Predicate<Employee> inIT = e -> e.getDept().equals("IT");
        Predicate<Employee> highPaid = e -> e.getSalary() > 60000;
        System.out.println("  IT employees          : " + names(employees, inIT));
        System.out.println("  salary > 60000       : " + names(employees, highPaid));
        System.out.println("  IT AND salary > 60000: " + names(employees, inIT.and(highPaid)));
        System.out.println("  NOT IT               : " + names(employees, inIT.negate()));
        System.out.println("  IT OR salary > 90000 : " + names(employees, inIT.or(e -> e.getSalary() > 90000)));

        // ---------- 3. Function: transform ----------
        System.out.println("\n=== 3. Function<T,R> (transform) ===");
        Function<Employee, String> toEmail = e -> e.getName().toLowerCase() + "@company.com";
        Function<Employee, Double> bonus = e -> e.getSalary() * 0.10;
        Function<String, String> upper = String::toUpperCase;           // instance method reference
        for (Employee e : employees.subList(0, 3)) {
            System.out.printf("  %-6s email=%-20s bonus=%7.1f  upper(email)=%s%n",
                    e.getName(), toEmail.apply(e), bonus.apply(e), toEmail.andThen(upper).apply(e));
        }

        // ---------- 4. Consumer: display ----------
        System.out.println("\n=== 4. Consumer<T> (display) ===");
        Consumer<Employee> printName = e -> System.out.print("  " + e.getName());
        Consumer<Employee> printDept = e -> System.out.println(" works in " + e.getDept());
        employees.forEach(printName.andThen(printDept));
        System.out.println("  Method reference System.out::println on names:");
        employees.stream().map(Employee::getName).forEach(System.out::println);

        // ---------- 5. Supplier: generate ----------
        System.out.println("\n=== 5. Supplier<T> (generate) ===");
        Random random = new Random(7);
        int[] nextId = {201};
        String[] newNames = {"Nisha", "Dev", "Tara"};
        Supplier<Employee> newHire = () -> new Employee(nextId[0], newNames[nextId[0]++ - 201],
                "Trainee", 30000 + random.nextInt(5) * 1000);
        for (int i = 0; i < 3; i++) System.out.println("  generated: " + newHire.get());
        Supplier<List<Employee>> listFactory = ArrayList::new;          // constructor reference
        List<Employee> fresh = listFactory.get();
        System.out.println("  ArrayList::new supplied an empty list, size = " + fresh.size());

        // ---------- 6. Other built-in interfaces ----------
        System.out.println("\n=== 6. Other functional interfaces ===");
        BiFunction<Double, Double, Double> hike = (sal, pct) -> sal + sal * pct / 100;
        UnaryOperator<String> trim = String::trim;
        BinaryOperator<Double> max = Math::max;
        System.out.println("  BiFunction hike(50000, 10%) = " + hike.apply(50000.0, 10.0));
        System.out.println("  UnaryOperator trim(\"  hi  \") = [" + trim.apply("  hi  ") + "]");
        System.out.println("  BinaryOperator Math::max(3.5, 9.1) = " + max.apply(3.5, 9.1));

        // ---------- 7. Custom functional interface ----------
        SalaryRule taxRule = s -> s > 70000 ? s * 0.2 : s * 0.1;
        System.out.println("  custom @FunctionalInterface SalaryRule tax on 88000 = " + taxRule.compute(88000));
    }

    @FunctionalInterface
    interface SalaryRule { double compute(double salary); }

    static List<String> names(List<Employee> list, Predicate<Employee> p) {
        List<String> out = new ArrayList<>();
        for (Employee e : list) if (p.test(e)) out.add(e.getName());
        return out;
    }
}
