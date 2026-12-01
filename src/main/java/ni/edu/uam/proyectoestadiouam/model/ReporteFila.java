package ni.edu.uam.proyectoestadiouam.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Datos de un boleto para los reportes Jasper. */
public class ReporteFila {
    private final String codigo;
    private final String partido;
    private final LocalDateTime fechaVenta;
    private final LocalDateTime fechaIngreso;
    private final BigDecimal precio;
    private final String estadoPartido;

    public ReporteFila(String codigo, String partido, LocalDateTime fechaVenta,
                       LocalDateTime fechaIngreso, BigDecimal precio, String estadoPartido) {
        this.codigo = codigo;
        this.partido = partido;
        this.fechaVenta = fechaVenta;
        this.fechaIngreso = fechaIngreso;
        this.precio = precio;
        this.estadoPartido = estadoPartido;
    }

    public String getCodigo() { return codigo; }
    public String getPartido() { return partido; }
    public LocalDateTime getFechaVenta() { return fechaVenta; }
    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public BigDecimal getPrecio() { return precio; }
    public String getEstadoPartido() { return estadoPartido; }
}