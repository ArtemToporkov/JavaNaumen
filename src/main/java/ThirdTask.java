import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ThirdTask {

    public static void main(String[] args) {

        List<Employee> employees = new ArrayList<>();

        employees.add(new Employee("Гарри Поттер", 35, "рекрутинг", 5000.0));
        employees.add(new Employee("Властелин Колец", 28, "консалтинг", 3000.0));
        employees.add(new Employee("Гомер Симпсон", 40, "строительство", 7000.0));
        employees.add(new Employee("Штаны Квадратные", 25, "продажи", 20000.0));
        employees.add(new Employee("Владлен Мировой", 32, "работа с клиентом", 1000.0));

        List<Employee> sorted = employees.stream()
                .sorted(Comparator.comparing(Employee::getSalary))
                .toList();

        for (Employee employee : sorted) {
            System.out.println(employee);
        }

    }
}