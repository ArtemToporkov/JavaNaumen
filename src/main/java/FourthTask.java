import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FourthTask {

    public static void main(String[] args) {

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        HeaderExtractor extractor = new HeaderExtractor(client, mapper);
        extractor.extractAndPrintHeaders();

    }
}

class HeaderExtractor {

    private final HttpClient client;
    private final ObjectMapper objectMapper;

    public HeaderExtractor(HttpClient client, ObjectMapper objectMapper) {
        this.client = client;
        this.objectMapper = objectMapper;
    }

    public void extractAndPrintHeaders() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://httpbin.org/headers"))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode rootNode = objectMapper.readTree(response.body());
            JsonNode headersNode = rootNode.get("headers");

            if (headersNode != null && headersNode.isObject()) {
                List<String> headerValues = new ArrayList<>();
                Iterator<JsonNode> elements = headersNode.elements();

                while (elements.hasNext()) {
                    headerValues.add(elements.next().asText());
                }

                System.out.println(String.join(", ", headerValues));
            } else {
                System.out.println("no headers");
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("something went wrong with parsing response");
            throw new RuntimeException(e);
        }
    }
}