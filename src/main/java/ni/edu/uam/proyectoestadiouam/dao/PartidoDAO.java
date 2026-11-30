package ni.edu.uam.proyectoestadiouam.dao;

import jakarta.persistence.*;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PartidoDAO {
    public List<Partido> listar(){try(EntityManager em=JPAUtil.getEntityManager()){return em.createQuery("from Partido p order by p.fechaHora",Partido.class).getResultList();}}
    public Partido guardar(String local,String visitante,LocalDateTime fecha,int capacidad,BigDecimal precio){return escribir(em->{Partido p=new Partido(local,visitante,fecha,capacidad,precio);em.persist(p);return p;});}
    public Partido actualizar(long id,String local,String visitante,LocalDateTime fecha,int capacidad,BigDecimal precio){return escribir(em->{Partido p=em.find(Partido.class,id,LockModeType.PESSIMISTIC_WRITE);if(p==null)throw new IllegalArgumentException("Partido no encontrado.");long vendidos=em.createQuery("select count(b) from Boleto b where b.partido.id=:id",Long.class).setParameter("id",id).getSingleResult();if(capacidad<vendidos)throw new IllegalArgumentException("El aforo no puede ser menor que los boletos vendidos.");p.actualizar(local,visitante,fecha,capacidad,precio);return p;});}
    public void eliminar(long id){escribir(em->{Partido p=em.find(Partido.class,id,LockModeType.PESSIMISTIC_WRITE);if(p==null)throw new IllegalArgumentException("Partido no encontrado.");Long boletos=em.createQuery("select count(b) from Boleto b where b.partido.id=:id",Long.class).setParameter("id",id).getSingleResult();if(boletos>0)throw new IllegalArgumentException("No se puede eliminar un partido con boletos asociados.");em.remove(p);return null;});}
    public ResumenGeneral resumenGeneral(){try(EntityManager em=JPAUtil.getEntityManager()){
        Long cantidadPartidos=em.createQuery("select count(p) from Partido p",Long.class).getSingleResult();
        Long capacidadTotal=em.createQuery("select coalesce(sum(p.capacidad),0) from Partido p",Long.class).getSingleResult();
        Object[] boletos=em.createQuery("select count(b),count(b.fechaIngreso),coalesce(sum(b.precio),0) from Boleto b",Object[].class).getSingleResult();
        long vendidos=(Long)boletos[0];
        return new ResumenGeneral(Math.toIntExact(cantidadPartidos),vendidos,capacidadTotal-vendidos,(Long)boletos[1],(BigDecimal)boletos[2]);
    }}
    public List<DatosPartido> resumenPartidos(){try(EntityManager em=JPAUtil.getEntityManager()){return em.createQuery("from Partido p order by p.fechaHora",Partido.class).getResultList().stream().map(p->{Object[] r=em.createQuery("select count(b),count(b.fechaIngreso),coalesce(sum(b.precio),0) from Boleto b where b.partido.id=:id",Object[].class).setParameter("id",p.getId()).getSingleResult();int vendidos=((Long)r[0]).intValue();return new DatosPartido(p.getId(),p.getEncuentro(),p.getFechaHora().toLocalDate().toString(),p.getFechaHora().toLocalTime().toString(),p.getCapacidad(),vendidos,p.getCapacidad()-vendidos,((Long)r[1]).intValue(),"C$ "+r[2]);}).toList();}}
    private <T>T escribir(java.util.function.Function<EntityManager,T> operacion){try(EntityManager em=JPAUtil.getEntityManager()){EntityTransaction tx=em.getTransaction();try{tx.begin();T valor=operacion.apply(em);tx.commit();return valor;}catch(RuntimeException e){if(tx.isActive())tx.rollback();throw e;}}}
}
