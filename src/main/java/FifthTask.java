import java.io.IOException;
import java.nio.file.*;
import java.util.Scanner;

public class FifthTask implements Task {

    private volatile boolean running = false;
    private Thread workerThread;

    private final Path first;
    private final Path second;

    public FifthTask(String first, String second) {

        this.first = Paths.get(first);
        this.second = Paths.get(second);

    }

    @Override
    public void start() {

        if (running) {
            System.out.println("sync is already running");
            return;
        }

        running = true;
        System.out.println("sync started, press enter to stop / exit");

        workerThread = new Thread(() -> {
            try {
                Files.createDirectories(second);

                try (DirectoryStream<Path> stream = Files.newDirectoryStream(first)) {
                    for (Path file : stream) {
                        if (!running || Thread.currentThread().isInterrupted()) {
                            break;
                        }

                        if (Files.isRegularFile(file)) {
                            Path targetFile = second.resolve(file.getFileName());
                            Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                            System.out.println("copied file: " + file.getFileName());
                        }
                    }
                }

            } catch (IOException e) {
                if (running) {
                    throw new RuntimeException(e);
                }
            } finally {
                running = false;
                System.out.println("done");
            }
        }, "folder-sync-thread");

        workerThread.start();
    }

    @Override
    public void stop() {

        if (!running) {
            return;
        }

        running = false;
        if (workerThread != null) {
            workerThread.interrupt();
        }
        System.out.println("sync stopped");

    }

    public void waitForCompletion() {

        if (workerThread == null) {
            return;
        }

        try {
            workerThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

    public static void main(String[] args) {

        FifthTask task = new FifthTask("first", "second");
        task.start();

        try (Scanner scanner = new Scanner(System.in)) {
            scanner.nextLine();
        }

        task.stop();
        task.waitForCompletion();

    }
}