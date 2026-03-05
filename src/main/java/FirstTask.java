import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class FirstTask {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        if (n == 0) {
            System.out.println("[]");
            System.out.println("0");
            return;
        }

        int[] array = new int[n];
        Random random = new Random();

        for (int i = 0; i < n; i++) {
            array[i] = random.nextInt(0, 100);
        }

        System.out.println(Arrays.toString(array));

        double sum = 0;
        for (int value : array) {
            sum += value;
        }

        System.out.println(sum / n);

    }
}