import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Practical17 {
    static class Employee {
        final String name;
        final int salary;

        Employee(String name, int salary) {
            this.name = name;
            this.salary = salary;
        }

        @Override
        public String toString() {
            return name + " earns Rs. " + salary;
        }
    }

    public static void main(String[] args) throws Exception {
        List<Employee> staff = new ArrayList<>();
        staff.add(new Employee("Riya", 45000));
        staff.add(new Employee("Karan", 28000));
        Supplier<Employee> newHire = () -> new Employee("Meera", 35000);
        staff.add(newHire.get());

        staff.sort((a, b) -> Integer.compare(a.salary, b.salary));
        System.out.println("Employees in salary order:");
        staff.forEach(System.out::println);

        Predicate<Employee> aboveLimit = e -> e.salary > 30000;
        Function<Employee, String> getName = e -> e.name;
        Consumer<String> display = System.out::println;
        List<String> names = new ArrayList<>();
        for (Employee e : staff) {
            if (aboveLimit.test(e)) {
                names.add(getName.apply(e));
            }
        }
        String summary = "Salary above Rs. 30000: " + String.join(", ", names);
        display.accept(summary);
        LabDb.saveResult(17, summary);
    }
}
