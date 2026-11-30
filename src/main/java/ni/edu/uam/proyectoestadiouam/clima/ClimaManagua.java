package ni.edu.uam.proyectoestadiouam.clima;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ClimaManagua {
    private static final String URL = "https://api.open-meteo.com/v1/forecast"
            + "?latitude=12.1089&longitude=-86.2575&current=temperature_2m,precipitation"
            + "&timezone=America%2FManagua";

    public Condiciones consultar() throws IOException, InterruptedException {
        HttpClient cliente = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        HttpResponse<String> response = cliente.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("No se pudo consultar el clima.");
        }
        ObjectMapper mapper = new ObjectMapper();
        JsonNode actual = mapper.readTree(response.body()).path("current");
        if (!actual.path("temperature_2m").isNumber() || !actual.path("precipitation").isNumber()) {
            throw new IOException("La API no devolvió los datos esperados.");
        }
        return new Condiciones(actual.path("temperature_2m").asDouble(),
                actual.path("precipitation").asDouble());
    }

    public static class Condiciones {
        private final double temperatura;
        private final double precipitacion;

        public Condiciones(double temperatura, double precipitacion) {
            this.temperatura = temperatura;
            this.precipitacion = precipitacion;
        }

        public double getTemperatura() { return temperatura; }
        public double getPrecipitacion() { return precipitacion; }
    }
}
