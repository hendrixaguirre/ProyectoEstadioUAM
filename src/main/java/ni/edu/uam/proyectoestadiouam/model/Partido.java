package ni.edu.uam.proyectoestadiouam.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "partidos")
public class Partido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "equipo_local", nullable = false, length = 80) private String equipoLocal;
    @Column(name = "equipo_visitante", nullable = false, length = 80) private String equipoVisitante;
    @Column(name = "fecha_hora", nullable = false) private LocalDateTime fechaHora;
    @Column(nullable = false) private int capacidad;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal precio;
    protected Partido() { }
    public Partido(String local, String visitante, LocalDateTime fechaHora, int capacidad, BigDecimal precio) { actualizar(local, visitante, fechaHora, capacidad, precio); }
    public void actualizar(String local, String visitante, LocalDateTime fechaHora, int capacidad, BigDecimal precio) {
        if (local == null || local.isBlank() || visitante == null || visitante.isBlank()) throw new IllegalArgumentException("Indica ambos equipos.");
        if (local.strip().equalsIgnoreCase(visitante.strip())) throw new IllegalArgumentException("Los equipos deben ser distintos.");
        if (fechaHora == null || fechaHora.isBefore(LocalDateTime.now())) throw new IllegalArgumentException("La fecha del partido debe ser futura.");
        if (capacidad < 1) throw new IllegalArgumentException("El aforo debe ser mayor que cero.");
        if (precio == null || precio.signum() < 0 || precio.scale() > 2) throw new IllegalArgumentException("El precio debe ser positivo y admitir hasta dos decimales.");
        this.equipoLocal=local.strip(); this.equipoVisitante=visitante.strip(); this.fechaHora=fechaHora; this.capacidad=capacidad; this.precio=precio.setScale(2);
    }
    public Long getId(){return id;} public String getEquipoLocal(){return equipoLocal;} public String getEquipoVisitante(){return equipoVisitante;}
    public LocalDateTime getFechaHora(){return fechaHora;} public int getCapacidad(){return capacidad;} public BigDecimal getPrecio(){return precio;}
    public String getEncuentro(){return equipoLocal+" vs "+equipoVisitante;}
}
