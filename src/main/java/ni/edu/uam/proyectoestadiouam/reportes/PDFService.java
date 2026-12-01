package ni.edu.uam.proyectoestadiouam.reportes;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JREmptyDataSource;
import ni.edu.uam.proyectoestadiouam.model.Boleto;
import ni.edu.uam.proyectoestadiouam.dao.BoletoDAO;

import java.io.File;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Genera el comprobante PDF correspondiente a un boleto individual. */
public class PDFService {
    private static final String PLANTILLA = "/ni/edu/uam/proyectoestadiouam/reportes/boleto.jrxml";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void generarBoleto(Boleto boleto, File destino) throws Exception {
        if (boleto == null || destino == null) {
            throw new IllegalArgumentException("El boleto y el archivo de destino son obligatorios.");
        }

        boleto = new BoletoDAO().obtenerParaExportar(boleto.getId());

        try (InputStream plantilla = PDFService.class.getResourceAsStream(PLANTILLA)) {
            if (plantilla == null) {
                throw new IllegalStateException("No se encontró la plantilla PDF del boleto.");
            }
            JasperReport reporte = JasperCompileManager.compileReport(plantilla);
            Map<String, Object> parametros = new HashMap<>();
            parametros.put("REPORT_LOCALE", Locale.forLanguageTag("es-NI"));
            parametros.put("codigo", boleto.getCodigo());
            parametros.put("partido", boleto.getPartido().getEncuentro());
            parametros.put("fechaPartido", boleto.getPartido().getFechaHora().format(FECHA));
            parametros.put("fechaVenta", boleto.getFechaVenta().format(FECHA));
            parametros.put("precio", "C$ " + boleto.getPrecio().toPlainString());
            parametros.put("estado", boleto.getEstado());

            JasperPrint impresion = JasperFillManager.fillReport(reporte, parametros, new JREmptyDataSource(1));
            JasperExportManager.exportReportToPdfFile(impresion, destino.getAbsolutePath());
        }
    }
}