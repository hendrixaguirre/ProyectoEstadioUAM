package ni.edu.uam.proyectoestadiouam.clima;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class PronosticoClima {

    private static final Locale LOCALE =
            Locale.forLanguageTag("es-NI");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern(
                    "d 'de' MMMM 'de' yyyy, HH:mm",
                    LOCALE
            );

    private static final DateTimeFormatter FORMATO_INTERVALO =
            DateTimeFormatter.ofPattern("dd/MM HH:mm", LOCALE);

    private PronosticoClima() {
    }

    public static boolean mostrar(
            Window propietario,
            ClimaManagua clima,
            String encuentro,
            LocalDateTime fechaHora,
            boolean edicion) {

        AtomicBoolean confirmado = new AtomicBoolean(false);

        Stage ventana = new Stage();

        ventana.initOwner(propietario);
        ventana.initModality(Modality.WINDOW_MODAL);

        ventana.setTitle("Estadio UAM · Pronóstico del partido");

        BorderPane raiz = new BorderPane();

        raiz.setStyle("-fx-background-color: #eef3ef;");

        // ENCABEZADO

        Label titulo = new Label("Pronóstico del partido");

        titulo.getStyleClass().add("titulo");
        titulo.setStyle("-fx-font-size: 24px;");

        Label subtitulo = new Label(
                encuentro + " · " + fechaHora.format(FORMATO_FECHA)
        );

        subtitulo.getStyleClass().add("subtitulo");
        subtitulo.setWrapText(true);
        subtitulo.setMaxWidth(Double.MAX_VALUE);

        VBox encabezado = new VBox(5, titulo, subtitulo);

        encabezado.getStyleClass().add("encabezado");
        encabezado.setPadding(new Insets(16, 20, 16, 20));

        raiz.setTop(encabezado);

        // CONDICIÓN METEOROLÓGICA PRINCIPAL

        Label iconoClima = new Label("☁");

        iconoClima.setStyle(
                "-fx-font-family: 'Segoe UI Symbol';"
                        + "-fx-font-size: 40px;"
                        + "-fx-text-fill: #526e60;"
        );

        Label temperatura = new Label("— °C");

        temperatura.setStyle(
                "-fx-font-size: 30px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #1d533e;"
        );

        Label condicion = new Label(
                "Consultando pronóstico meteorológico..."
        );

        condicion.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-text-fill: #52645a;"
        );

        condicion.setWrapText(true);

        VBox informacionClima = new VBox(
                3, temperatura, condicion
        );

        HBox.setHgrow(informacionClima, Priority.ALWAYS);

        ProgressIndicator progreso = new ProgressIndicator();

        progreso.setPrefSize(32, 32);
        progreso.setMaxSize(32, 32);

        HBox climaPrincipal = new HBox(
                15, iconoClima, informacionClima, progreso
        );

        climaPrincipal.setAlignment(Pos.CENTER_LEFT);

        climaPrincipal.setPadding(
                new Insets(3, 4, 5, 4)
        );

        // TARJETAS METEOROLÓGICAS

        Label probabilidad = crearValor();
        Label precipitacion = crearValor();
        Label humedad = crearValor();
        Label viento = crearValor();

        GridPane tarjetas = new GridPane();

        tarjetas.setHgap(12);
        tarjetas.setVgap(12);

        ColumnConstraints columna1 = new ColumnConstraints();
        columna1.setPercentWidth(50);
        columna1.setHgrow(Priority.ALWAYS);

        ColumnConstraints columna2 = new ColumnConstraints();
        columna2.setPercentWidth(50);
        columna2.setHgrow(Priority.ALWAYS);

        tarjetas.getColumnConstraints().addAll(
                columna1, columna2
        );

        tarjetas.add(
                crearTarjeta(
                        "☂",
                        "Probabilidad de precipitación",
                        probabilidad
                ),
                0, 0
        );

        tarjetas.add(
                crearTarjeta(
                        "♧",
                        "Precipitación estimada",
                        precipitacion
                ),
                1, 0
        );

        tarjetas.add(
                crearTarjeta(
                        "◉",
                        "Humedad relativa",
                        humedad
                ),
                0, 1
        );

        tarjetas.add(
                crearTarjeta(
                        "≈",
                        "Velocidad del viento",
                        viento
                ),
                1, 1
        );

        // ADVERTENCIA METEOROLÓGICA

        Label tituloAviso = new Label(
                "Consultando condiciones del partido"
        );

        Label detalleAviso = new Label(
                "Obteniendo información de Open-Meteo "
                        + "para la fecha y hora seleccionadas."
        );

        tituloAviso.setWrapText(true);
        detalleAviso.setWrapText(true);

        VBox aviso = new VBox(6, tituloAviso, detalleAviso);

        aviso.setMaxWidth(Double.MAX_VALUE);

        aplicarAviso(
                aviso,
                tituloAviso,
                detalleAviso,
                "#e5eee8",
                "#365d4b"
        );

        // INFORMACIÓN DE LA FUENTE

        Label fuente = new Label(
                "Fuente: Open-Meteo · Managua, Nicaragua"
        );

        fuente.getStyleClass().add("mensaje");
        fuente.setWrapText(true);

        Label periodo = new Label("");

        periodo.setStyle(
                "-fx-font-size: 11px;"
                        + "-fx-text-fill: #52645a;"
        );

        periodo.setWrapText(true);

        Label nota = new Label(
                "El pronóstico es estimado y puede cambiar. "
                        + "Verifique nuevamente las condiciones "
                        + "antes del encuentro."
        );

        nota.setStyle(
                "-fx-font-size: 11px;"
                        + "-fx-text-fill: #52645a;"
        );

        nota.setWrapText(true);

        VBox contenido = new VBox(
                13,
                climaPrincipal,
                tarjetas,
                aviso,
                fuente,
                periodo,
                nota
        );

        contenido.setPadding(
                new Insets(15, 18, 15, 18)
        );

        raiz.setCenter(contenido);

        // BOTONES DE CONFIRMACIÓN

        String textoConfirmar = edicion
                ? "Confirmar cambios"
                : "Confirmar registro";

        Button btnConfirmar = new Button(textoConfirmar);

        btnConfirmar.getStyleClass().add("boton-principal");
        btnConfirmar.setDisable(true);

        Button btnCancelar = new Button("Cancelar");

        btnCancelar.getStyleClass().add("boton-secundario");
        btnCancelar.setCancelButton(true);

        btnCancelar.setOnAction(evento -> ventana.close());

        btnConfirmar.setOnAction(evento -> {

            confirmado.set(true);
            ventana.close();
        });

        HBox botones = new HBox(
                10, btnCancelar, btnConfirmar
        );

        botones.setAlignment(Pos.CENTER_RIGHT);

        botones.setPadding(
                new Insets(12, 18, 12, 18)
        );

        botones.setStyle(
                "-fx-background-color: #ffffff;"
                        + "-fx-border-color: #d6e1d9 transparent transparent transparent;"
                        + "-fx-border-width: 1 0 0 0;"
        );

        raiz.setBottom(botones);

        // CONFIGURACIÓN VISUAL

        Scene escena = new Scene(raiz, 670, 600);

        var css = PronosticoClima.class.getResource(
                "/ni/edu/uam/proyectoestadiouam/estadio.css"
        );

        if (css != null) {
            escena.getStylesheets().add(css.toExternalForm());
        }

        ventana.setScene(escena);
        ventana.setMinWidth(620);
        ventana.setMinHeight(600);
        ventana.setResizable(true);

        // CONSULTA ASÍNCRONA DEL PRONÓSTICO

        Task<ClimaManagua.Pronostico> tarea = new Task<>() {

            @Override
            protected ClimaManagua.Pronostico call()
                    throws Exception {

                return clima.consultarPronostico(fechaHora);
            }
        };

        tarea.setOnSucceeded(evento -> {

            ClimaManagua.Pronostico p = tarea.getValue();

            progreso.setVisible(false);
            progreso.setManaged(false);

            temperatura.setText(
                    formatear(p.temperatura(), "%.1f °C")
            );

            condicion.setText(p.descripcionClima());

            iconoClima.setText(
                    obtenerIcono(p.codigoClima())
            );

            probabilidad.setText(
                    formatear(
                            p.probabilidadPrecipitacion(),
                            "%.0f %%"
                    )
            );

            precipitacion.setText(
                    formatear(p.precipitacion(), "%.1f mm")
            );

            humedad.setText(
                    formatear(p.humedad(), "%.0f %%")
            );

            viento.setText(
                    formatear(p.viento(), "%.1f km/h")
            );

            periodo.setText(
                    "Intervalo de precipitación: "
                            + p.inicioHora().format(FORMATO_INTERVALO)
                            + " – "
                            + p.finHora().format(FORMATO_INTERVALO)
                            + ". Las demás variables se refieren "
                            + "al inicio de esa hora."
            );

            btnConfirmar.setText(textoConfirmar);

            if (p.tormenta()) {

                tituloAviso.setText(
                        "⚠ Posibilidad de tormenta eléctrica"
                );

                detalleAviso.setText(
                        "Se recomienda reconsiderar la programación "
                                + "del encuentro y consultar las alertas "
                                + "meteorológicas antes de realizarlo."
                );

                aplicarAviso(
                        aviso,
                        tituloAviso,
                        detalleAviso,
                        "#fbe9e6",
                        "#973b32"
                );

            } else if (p.riesgoElevado()) {

                boolean lluviaElevada =
                        (p.probabilidadPrecipitacion() != null
                                && p.probabilidadPrecipitacion() >= 70)
                                || (p.precipitacion() != null
                                && p.precipitacion() >= 5)
                                || (p.codigoClima() != null
                                && (p.codigoClima() == 65
                                || p.codigoClima() == 82));

                tituloAviso.setText(
                        lluviaElevada
                                ? "⚠ Probabilidad elevada de lluvia"
                                : "⚠ Condiciones meteorológicas desfavorables"
                );

                detalleAviso.setText(
                        "Se recomienda evaluar las condiciones "
                                + "meteorológicas antes de confirmar el encuentro."
                );

                aplicarAviso(
                        aviso,
                        tituloAviso,
                        detalleAviso,
                        "#fff3dc",
                        "#91621b"
                );

            } else if (p.riesgoModerado()) {

                tituloAviso.setText(
                        "⚠ Se recomienda precaución"
                );

                detalleAviso.setText(
                        "Existen condiciones meteorológicas que "
                                + "podrían afectar el desarrollo del partido."
                );

                aplicarAviso(
                        aviso,
                        tituloAviso,
                        detalleAviso,
                        "#fff3dc",
                        "#91621b"
                );

            } else if (!p.datosCompletos()) {

                tituloAviso.setText(
                        "⚠ Pronóstico parcialmente disponible"
                );

                detalleAviso.setText(
                        "Algunos datos meteorológicos no están "
                                + "disponibles. No es posible evaluar "
                                + "completamente las condiciones."
                );

                aplicarAviso(
                        aviso,
                        tituloAviso,
                        detalleAviso,
                        "#fff3dc",
                        "#91621b"
                );

            } else {

                tituloAviso.setText(
                        "✓ Sin advertencias según los criterios del sistema"
                );

                detalleAviso.setText(
                        "Los datos pronosticados no superan los "
                                + "umbrales de precaución establecidos."
                );

                aplicarAviso(
                        aviso,
                        tituloAviso,
                        detalleAviso,
                        "#e7f2e9",
                        "#24684d"
                );
            }

            if (!p.datosCompletos()) {

                btnConfirmar.setText(
                        "Confirmar con datos parciales"
                );

                if (p.riesgoElevado() || p.riesgoModerado()) {

                    detalleAviso.setText(
                            detalleAviso.getText()
                                    + " Algunos datos tampoco "
                                    + "están disponibles."
                    );
                }
            }

            btnConfirmar.setDisable(false);
        });

        tarea.setOnFailed(evento -> {

            progreso.setVisible(false);
            progreso.setManaged(false);

            temperatura.setText("No disponible");
            temperatura.setStyle(
                    "-fx-font-size: 23px;"
                            + "-fx-font-weight: bold;"
                            + "-fx-text-fill: #52645a;"
            );

            condicion.setText(
                    "No se pudo obtener el pronóstico."
            );

            iconoClima.setText("⚠");

            probabilidad.setText("No disponible");
            precipitacion.setText("No disponible");
            humedad.setText("No disponible");
            viento.setText("No disponible");

            tituloAviso.setText(
                    "⚠ Pronóstico no disponible"
            );

            Throwable error = tarea.getException();

            String detalle = error instanceof IOException
                    && error.getMessage() != null
                    ? error.getMessage()
                    : "No fue posible consultar Open-Meteo.";

            detalleAviso.setText(
                    detalle
                            + "\nNo se ha podido validar el clima. "
                            + "Puede cancelar o confirmar "
                            + "sin información meteorológica."
            );

            aplicarAviso(
                    aviso,
                    tituloAviso,
                    detalleAviso,
                    "#fff3dc",
                    "#91621b"
            );

            btnConfirmar.setText(
                    "Confirmar sin pronóstico"
            );

            btnConfirmar.setDisable(false);
        });

        ventana.setOnHidden(evento -> {

            if (!tarea.isDone()) {
                tarea.cancel(true);
            }
        });

        Thread hilo = new Thread(
                tarea, "pronostico-partido"
        );

        hilo.setDaemon(true);
        hilo.start();

        ventana.centerOnScreen();
        ventana.showAndWait();

        return confirmado.get();
    }

    private static Label crearValor() {

        Label valor = new Label("—");

        valor.setWrapText(true);

        valor.setStyle(
                "-fx-font-size: 21px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #1d533e;"
        );

        return valor;
    }

    private static VBox crearTarjeta(
            String simbolo, String titulo, Label valor) {

        Label icono = new Label(simbolo);

        icono.setStyle(
                "-fx-font-family: 'Segoe UI Symbol';"
                        + "-fx-font-size: 17px;"
                        + "-fx-text-fill: #526e60;"
        );

        Label etiqueta = new Label(titulo);

        etiqueta.setWrapText(true);

        etiqueta.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: #4f6458;"
        );

        HBox cabecera = new HBox(7, icono, etiqueta);

        cabecera.setAlignment(Pos.CENTER_LEFT);

        VBox tarjeta = new VBox(8, cabecera, valor);

        tarjeta.setPadding(new Insets(13));
        tarjeta.setMinHeight(85);
        tarjeta.setMaxWidth(Double.MAX_VALUE);

        tarjeta.setStyle(
                "-fx-background-color: #ffffff;"
                        + "-fx-background-radius: 8;"
                        + "-fx-border-color: #d6e1d9;"
                        + "-fx-border-radius: 8;"
        );

        return tarjeta;
    }

    private static void aplicarAviso(
            VBox aviso,
            Label titulo,
            Label detalle,
            String fondo,
            String color) {

        aviso.setPadding(new Insets(13, 15, 13, 15));

        aviso.setStyle(
                "-fx-background-color: " + fondo + ";"
                        + "-fx-background-radius: 7;"
        );

        titulo.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + color + ";"
        );

        detalle.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: " + color + ";"
        );
    }

    private static String formatear(
            Double valor, String formato) {

        return valor == null
                ? "No disponible"
                : String.format(LOCALE, formato, valor);
    }

    private static String obtenerIcono(Integer codigo) {

        if (codigo == null) {
            return "☁";
        }

        return switch (codigo) {

            case 0, 1 -> "☀";

            case 2, 3, 45, 48 -> "☁";

            case 95, 96, 99 -> "ϟ";

            case 71, 73, 75, 77, 85, 86 -> "❄";

            default -> "☂";
        };
    }
}