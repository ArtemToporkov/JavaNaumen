import java.io.IOException;
import java.nio.file.*;

public class FifthTask implements Task {

    private boolean running = false;

    private final Path first;
    private final Path second;

    public FifthTask(String first, String second) {

        this.first = Paths.get(first);
        this.second = Paths.get(second);

    }

    @Override
    public void start() {

        running = true;
        System.out.println("sync started");

        try {

            DirectoryStream<Path> stream = Files.newDirectoryStream(first);

            for (Path file : stream) {
                if (!running) {
                    break;
                }

                if (Files.isRegularFile(file)) {
                    Path targetFile = second.resolve(file.getFileName());
                    Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("Скопирован файл: " + file.getFileName());
                }
            }

            stream.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println("done");
    }

    @Override
    public void stop() {

        running = false;
        System.out.println("sync stopped");

    }

    public static void main(String[] args) {

        FifthTask task = new FifthTask("first", "second");
        task.start();

    }
}