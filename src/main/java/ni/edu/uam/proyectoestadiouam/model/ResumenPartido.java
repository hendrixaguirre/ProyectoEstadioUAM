package ni.edu.uam.proyectoestadiouam.model;
import java.math.BigDecimal;
public class ResumenPartido {

    private int vendidos;
    private int disponibles;
    private int asistencias;
    private BigDecimal recaudacion;


    public ResumenPartido(int vendidos, int disponibles,  int asistencias,
                          BigDecimal recaudacion){

        this.vendidos = vendidos;
        this.disponibles = disponibles;
        this.asistencias = asistencias;
        this.recaudacion = recaudacion;

    }

    public int getVendidos(){
        return vendidos;

    }

    public int getDisponibles(){
        return disponibles;

    }
    public int getAsistencias(){
        return asistencias;

    }
    public BigDecimal getRecaudacion(){
        return recaudacion;

    }

}
