
package ni.edu.uam.proyectoestadiouam.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Entity
@Table(name = "boletos")
public class Boleto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partido_id", nullable = false)
    private Partido partido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id")
    private Venta venta;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "fecha_venta", nullable = false)
    private LocalDateTime fechaVenta;

    @Column(name = "fecha_ingreso")
    private LocalDateTime fechaIngreso;

    public Boleto() {
    }

    public Boleto(Partido partido, LocalDateTime fechaVenta) {
        this.partido = partido;
        this.fechaVenta = fechaVenta;
        this.precio = partido.getPrecio();
        this.codigo = "UAM-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase();
    }

    public Long getId() {
        return id;
    }

    public Partido getPartido() {
        return partido;
    }

    public Long getPartidoId() {
        return partido.getId();
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    public String getCodigo() {
        return codigo;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public LocalDateTime getFechaVenta() {
        return fechaVenta;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public boolean isUtilizado() {
        return fechaIngreso != null;
    }

    public void registrarIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getPrecioTexto() {
        return "C$ " + precio.toPlainString();
    }

    public String getEstado() {
        return isUtilizado() ? "Utilizado" : "Sin usar";
    }

    public String getFechaIngresoTexto() {
        if (fechaIngreso == null) {
            return "";
        }

        return fechaIngreso.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        );
    }
}
