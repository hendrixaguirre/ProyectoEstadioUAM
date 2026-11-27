
package ni.edu.uam.proyectoestadiouam.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partido_id", nullable = false)
    private Partido partido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha_venta", nullable = false)
    private LocalDateTime fechaVenta;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    public Venta() {
    }

    public Venta(Partido partido, Usuario usuario,
                 LocalDateTime fechaVenta, int cantidad,
                 BigDecimal total) {

        this.partido = partido;
        this.usuario = usuario;
        this.fechaVenta = fechaVenta;
        this.cantidad = cantidad;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public Partido getPartido() {
        return partido;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDateTime getFechaVenta() {
        return fechaVenta;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getPartidoTexto() {
        return partido.getEncuentro();
    }

    public String getUsuarioTexto() {
        return usuario.getNombre();
    }

    public String getFechaTexto() {
        return fechaVenta.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        );
    }

    public String getTotalTexto() {
        return "C$ " + total.toPlainString();
    }
}
