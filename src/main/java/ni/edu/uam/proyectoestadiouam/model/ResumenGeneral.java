package ni.edu.uam.proyectoestadiouam.model;

import java.math.BigDecimal;

public record ResumenGeneral(int partidos,long boletosVendidos,long espaciosDisponibles,long asistencias,BigDecimal recaudacion) { }
