import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FourthTask {

    public static void main(String[] args) {

        try (HttpClient client = HttpClient.newHttpClient()) {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://httpbin.org/headers"))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            String body = response.body();

            int start = body.indexOf("\"headers\":");
            if (start == -1) {
                System.out.println("no headers");
                return;
            }

            int openBrace = body.indexOf("{", start);
            int closeBrace = body.indexOf("}", openBrace);

            String headersBlock = body.substring(openBrace + 1, closeBrace);

            headersBlock = headersBlock.replace("\n", "").replace(" ", "");

            String[] pairs = headersBlock.split(",");

            for (int i = 0; i < pairs.length; i++) {
                String pair = pairs[i];

                String[] keyValue = pair.split(":");

                if (keyValue.length == 2) {
                    String value = keyValue[1].replace("\"", "");
                    System.out.print(value);

                    if (i < pairs.length - 1) {
                        System.out.print(", ");
                    }
                }
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}