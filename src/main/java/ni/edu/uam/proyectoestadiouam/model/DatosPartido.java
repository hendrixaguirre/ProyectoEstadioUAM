package ni.edu.uam.proyectoestadiouam.model;

import java.time.format.DateTimeFormatter;

public record DatosPartido(long id,String encuentro,String fecha,String hora,int capacidad,int vendidos,int disponibles,int asistencia,String recaudacion,String estado) {
    public static DatosPartido desde(Partido p,ResumenPartido r){return new DatosPartido(p.getId(),p.getEncuentro(),p.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),p.getFechaHora().format(DateTimeFormatter.ofPattern("HH:mm")),p.getCapacidad(),r.getVendidos(),p.estaProgramado()?r.getDisponibles():0,r.getAsistencias(),"C$ "+r.getRecaudacion().toPlainString(),p.getEstado());}
}