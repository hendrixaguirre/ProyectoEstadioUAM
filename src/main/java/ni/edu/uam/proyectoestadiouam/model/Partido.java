package ni.edu.uam.proyectoestadiouam.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.ZoneId;

@Entity
@Table(name = "partidos")
public class Partido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "equipo_local", nullable = false, length = 80) private String equipoLocal;
    @Column(name = "equipo_visitante", nullable = false, length = 80) private String equipoVisitante;
    @Column(name = "fecha_hora", nullable = false) private LocalDateTime fechaHora;
    @Column(nullable = false) private int capacidad;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal precio;
    @Column(nullable = false, length = 15) private String estado = "PROGRAMADO";
    @Column(name = "fecha_cierre") private LocalDateTime fechaCierre;
    @Column(name = "usuario_cierre_id") private Long usuarioCierreId;
    @Column(name = "motivo_cancelacion", length = 250) private String motivoCancelacion;

    protected Partido() { }
    public Partido(String local, String visitante, LocalDateTime fechaHora, int capacidad, BigDecimal precio) { actualizar(local, visitante, fechaHora, capacidad, precio); }
    public void actualizar(String local, String visitante, LocalDateTime fechaHora, int capacidad, BigDecimal precio) {
        if (!estaProgramado()) throw new IllegalStateException("No se puede modificar un partido cancelado o finalizado.");
        if (local == null || local.isBlank() || visitante == null || visitante.isBlank()) throw new IllegalArgumentException("Indica ambos equipos.");
        if (local.strip().equalsIgnoreCase(visitante.strip())) throw new IllegalArgumentException("Los equipos deben ser distintos.");
        if (fechaHora == null || fechaHora.isBefore(LocalDateTime.now())) throw new IllegalArgumentException("La fecha del partido debe ser futura.");
        if (capacidad < 1) throw new IllegalArgumentException("El aforo debe ser mayor que cero.");
        if (precio == null || precio.signum() < 0 || precio.scale() > 2) throw new IllegalArgumentException("El precio debe ser positivo y admitir hasta dos decimales.");
        this.equipoLocal=local.strip(); this.equipoVisitante=visitante.strip(); this.fechaHora=fechaHora; this.capacidad=capacidad; this.precio=precio.setScale(2);
    }

    public void cancelar(Long usuarioId, String motivo) {
        if (!estaProgramado()) {
            throw new IllegalStateException("Solo se pueden cancelar partidos programados.");
        }
        if (usuarioId == null) {
            throw new IllegalArgumentException("Debe identificarse el usuario responsable.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el motivo de cancelación.");
        }
        if (motivo.strip().length() > 250) {
            throw new IllegalArgumentException("El motivo no puede superar los 250 caracteres.");
        }

        this.estado = "CANCELADO";
        this.fechaCierre = LocalDateTime.now(ZoneId.of("America/Managua"));
        this.usuarioCierreId = usuarioId;
        this.motivoCancelacion = motivo.strip();
    }

    public void finalizar(Long usuarioId) {
        if (!estaProgramado()) {
            throw new IllegalStateException("Solo se pueden finalizar partidos programados.");
        }
        if (!puedeFinalizar()) {
            throw new IllegalStateException("No se puede finalizar el partido antes de su fecha programada.");
        }
        if (usuarioId == null) {
            throw new IllegalArgumentException("Debe identificarse el usuario responsable.");
        }

        this.estado = "FINALIZADO";
        this.fechaCierre = LocalDateTime.now(ZoneId.of("America/Managua"));
        this.usuarioCierreId = usuarioId;
        this.motivoCancelacion = null;
    }

    public boolean estaProgramado() {
        return "PROGRAMADO".equals(estado);
    }

    public boolean puedeFinalizar() {
        return estaProgramado()
                && fechaHora != null
                && !LocalDate.now(ZoneId.of("America/Managua")).isBefore(fechaHora.toLocalDate());
    }

    public Long getId(){return id;} public String getEquipoLocal(){return equipoLocal;} public String getEquipoVisitante(){return equipoVisitante;}
    public LocalDateTime getFechaHora(){return fechaHora;} public int getCapacidad(){return capacidad;} public BigDecimal getPrecio(){return precio;}
    public String getEncuentro(){return equipoLocal+" vs "+equipoVisitante;}
    public String getEstado(){return estado;}
    public LocalDateTime getFechaCierre(){return fechaCierre;}
    public Long getUsuarioCierreId(){return usuarioCierreId;}
    public String getMotivoCancelacion(){return motivoCancelacion;}
}