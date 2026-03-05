import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class SecondTask {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        if (n == 0) {
            System.out.println("[]");
            System.out.println("[]");
            return;
        }

        ArrayList<Double> list = new ArrayList<>(n);
        Random random = new Random();

        for (int i = 0; i < n; i++) {
            list.add(random.nextDouble(0, 100));
        }

        System.out.println(list);

        bubbleSort(list);

        System.out.println(list);

    }

    private static void bubbleSort(ArrayList<Double> list) {

        int size = list.size();

        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - i - 1; j++) {
                if (list.get(j) > list.get(j + 1)) {
                    double temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }

    }
}