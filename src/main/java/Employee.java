public class Employee {

    private final String fullName;
    private final Integer age;
    private final String department;
    private final Double salary;

    public Employee(String fullName, Integer age, String department, Double salary) {
        this.fullName = fullName;
        this.age = age;
        this.department = department;
        this.salary = salary;
    }

    public String getFullName() {
        return fullName;
    }

    public Integer getAge() {
        return age;
    }

    public String getDepartment() {
        return department;
    }

    public Double getSalary() {
        return salary;
    }

    @Override
    public String toString() {
        return String.format("{ fullName = %s age = %s department = %s salary = %s }",  fullName, age, department, salary);
    }
}