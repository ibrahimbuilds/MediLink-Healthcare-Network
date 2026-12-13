package Tasks;

import java.net.*;
import java.net.http.*;

public class FloodSimulator {
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        String url = "http://localhost:8080/search?name=Ali";

        for (int i = 1; i <= 50; i++) {
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<Void> res = client.send(req, HttpResponse.BodyHandlers.discarding());
            System.out.println("Req #" + i + " -> " + res.statusCode());
        }
    }
}
