package ni.edu.uam.proyectoestadiouam.clima;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public class ClimaManagua {

    private static final String URL =
            "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=12.1089&longitude=-86.2575"
                    + "&current=temperature_2m,precipitation"
                    + "&timezone=America%2FManagua";

    private static final String URL_PRONOSTICO =
            "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=12.1089&longitude=-86.2575"
                    + "&hourly=temperature_2m,relative_humidity_2m,"
                    + "precipitation_probability,precipitation,"
                    + "weather_code,wind_speed_10m"
                    + "&temperature_unit=celsius"
                    + "&wind_speed_unit=kmh"
                    + "&precipitation_unit=mm"
                    + "&timezone=America%2FManagua"
                    + "&forecast_days=16";

    private static final ZoneId ZONA_MANAGUA =
            ZoneId.of("America/Managua");

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public Condiciones consultar()
            throws IOException, InterruptedException {

        JsonNode actual = consultarAPI(URL).path("current");

        if (!actual.path("temperature_2m").isNumber()
                || !actual.path("precipitation").isNumber()) {

            throw new IOException(
                    "La API no devolvió los datos esperados."
            );
        }

        return new Condiciones(
                actual.path("temperature_2m").asDouble(),
                actual.path("precipitation").asDouble()
        );
    }

    public Pronostico consultarPronostico(LocalDateTime fechaHora)
            throws IOException, InterruptedException {

        if (fechaHora == null) {
            throw new IllegalArgumentException(
                    "Seleccione la fecha y hora del partido."
            );
        }

        LocalDate hoy = LocalDate.now(ZONA_MANAGUA);

        LocalDate fechaLimite = hoy.plusDays(15);

        if (fechaHora.toLocalDate().isBefore(hoy)
                || fechaHora.toLocalDate().isAfter(fechaLimite)) {

            throw new IOException(
                    "La fecha seleccionada está fuera del período "
                            + "de pronóstico disponible en Open-Meteo."
            );
        }

        JsonNode hourly = consultarAPI(URL_PRONOSTICO).path("hourly");

        JsonNode tiempos = hourly.path("time");

        if (!tiempos.isArray() || tiempos.isEmpty()) {

            throw new IOException(
                    "Open-Meteo no devolvió horarios de pronóstico."
            );
        }

        LocalDateTime inicioHora =
                fechaHora.truncatedTo(ChronoUnit.HOURS);

        LocalDateTime finHora = inicioHora.plusHours(1);

        int indiceHora = buscarHora(tiempos, inicioHora);
        int indicePrecipitacion = buscarHora(tiempos, finHora);

        if (indiceHora < 0) {

            throw new IOException(
                    "No existe pronóstico para la fecha y hora seleccionadas."
            );
        }

        Double temperatura = obtenerNumero(
                hourly, "temperature_2m", indiceHora
        );

        Double humedad = obtenerNumero(
                hourly, "relative_humidity_2m", indiceHora
        );

        Double viento = obtenerNumero(
                hourly, "wind_speed_10m", indiceHora
        );

        Double probabilidad = obtenerNumero(
                hourly, "precipitation_probability", indicePrecipitacion
        );

        Double precipitacion = obtenerNumero(
                hourly, "precipitation", indicePrecipitacion
        );

        Double codigo = obtenerNumero(
                hourly, "weather_code", indicePrecipitacion
        );

        Integer codigoClima =
                codigo == null ? null : codigo.intValue();

        if (temperatura == null && humedad == null
                && viento == null && probabilidad == null
                && precipitacion == null && codigoClima == null) {

            throw new IOException(
                    "No hay datos meteorológicos disponibles para este partido."
            );
        }

        return new Pronostico(
                inicioHora,
                finHora,
                temperatura,
                probabilidad,
                precipitacion,
                humedad,
                viento,
                codigoClima
        );
    }

    private JsonNode consultarAPI(String url)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = cliente.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {

            throw new IOException(
                    "No se pudo consultar el clima. Código HTTP: "
                            + response.statusCode()
            );
        }

        JsonNode respuesta = mapper.readTree(response.body());

        if (respuesta == null
                || !respuesta.isObject()
                || respuesta.path("error").asBoolean(false)) {

            throw new IOException(
                    "Open-Meteo no devolvió una respuesta válida."
            );
        }

        return respuesta;
    }

    private int buscarHora(JsonNode tiempos, LocalDateTime hora) {

        for (int i = 0; i < tiempos.size(); i++) {

            try {

                LocalDateTime fechaAPI = LocalDateTime.parse(
                        tiempos.get(i).asText()
                );

                if (fechaAPI.equals(hora)) {
                    return i;
                }

            } catch (java.time.format.DateTimeParseException ignored) {
            }
        }

        return -1;
    }

    private Double obtenerNumero(
            JsonNode hourly, String variable, int indice) {

        if (indice < 0) {
            return null;
        }

        JsonNode arreglo = hourly.path(variable);

        if (!arreglo.isArray() || indice >= arreglo.size()) {
            return null;
        }

        JsonNode valor = arreglo.get(indice);

        if (valor == null || !valor.isNumber()) {
            return null;
        }

        double numero = valor.asDouble();

        return Double.isFinite(numero) ? numero : null;
    }

    public static class Condiciones {

        private final double temperatura;
        private final double precipitacion;

        public Condiciones(
                double temperatura, double precipitacion) {

            this.temperatura = temperatura;
            this.precipitacion = precipitacion;
        }

        public double getTemperatura() {
            return temperatura;
        }

        public double getPrecipitacion() {
            return precipitacion;
        }
    }

    public record Pronostico(
            LocalDateTime inicioHora,
            LocalDateTime finHora,
            Double temperatura,
            Double probabilidadPrecipitacion,
            Double precipitacion,
            Double humedad,
            Double viento,
            Integer codigoClima
    ) {

        public String descripcionClima() {

            if (codigoClima == null) {
                return "Condición meteorológica no disponible";
            }

            return switch (codigoClima) {

                case 0 -> "Cielo despejado";
                case 1 -> "Mayormente despejado";
                case 2 -> "Parcialmente nublado";
                case 3 -> "Cielo nublado";

                case 45, 48 -> "Niebla";

                case 51, 53, 55 -> "Llovizna";
                case 56, 57 -> "Llovizna helada";

                case 61 -> "Lluvia ligera";
                case 63 -> "Lluvia moderada";
                case 65 -> "Lluvia intensa";

                case 66, 67 -> "Lluvia helada";

                case 71, 73, 75, 77 -> "Nevadas";

                case 80 -> "Chubascos ligeros";
                case 81 -> "Chubascos moderados";
                case 82 -> "Chubascos intensos";

                case 85, 86 -> "Chubascos de nieve";

                case 95 -> "Tormenta eléctrica";
                case 96, 99 -> "Tormenta eléctrica con granizo";

                default -> "Condición meteorológica no identificada";
            };
        }

        public boolean datosCompletos() {

            return temperatura != null
                    && probabilidadPrecipitacion != null
                    && precipitacion != null
                    && humedad != null
                    && viento != null
                    && codigoClima != null
                    && !descripcionClima().equals(
                    "Condición meteorológica no identificada"
            );
        }

        public boolean tormenta() {

            return codigoClima != null
                    && codigoClima >= 95
                    && codigoClima <= 99;
        }

        public boolean riesgoElevado() {

            return tormenta()
                    || (probabilidadPrecipitacion != null
                    && probabilidadPrecipitacion >= 70)
                    || (precipitacion != null && precipitacion >= 5)
                    || (viento != null && viento >= 40)
                    || (codigoClima != null
                    && (codigoClima == 65 || codigoClima == 82));
        }

        public boolean riesgoModerado() {

            return (probabilidadPrecipitacion != null
                    && probabilidadPrecipitacion >= 40)
                    || (precipitacion != null && precipitacion >= 0.1)
                    || (viento != null && viento >= 25)
                    || (codigoClima != null
                    && codigoClima >= 45 && codigoClima <= 86);
        }
    }
}