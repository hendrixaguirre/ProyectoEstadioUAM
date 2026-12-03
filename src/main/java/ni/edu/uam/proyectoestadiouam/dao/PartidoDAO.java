package ni.edu.uam.proyectoestadiouam.dao;

import jakarta.persistence.*;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.*;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PartidoDAO {
    public List<Partido> listar(){verificarGestion();try(EntityManager em=JPAUtil.getEntityManager()){return em.createQuery("from Partido p order by p.fechaHora",Partido.class).getResultList();}}
    public Partido guardar(String local,String visitante,LocalDateTime fecha,int capacidad,BigDecimal precio){return escribir(em->{verificarAdministrador(em);Partido p=new Partido(local,visitante,fecha,capacidad,precio);em.persist(p);return p;});}
    public Partido actualizar(long id,String local,String visitante,LocalDateTime fecha,int capacidad,BigDecimal precio){return escribir(em->{verificarAdministrador(em);Partido p=em.find(Partido.class,id,LockModeType.PESSIMISTIC_WRITE);if(p==null)throw new IllegalArgumentException("Partido no encontrado.");long vendidos=em.createQuery("select count(b) from Boleto b where b.partido.id=:id",Long.class).setParameter("id",id).getSingleResult();if(capacidad<vendidos)throw new IllegalArgumentException("El aforo no puede ser menor que los boletos vendidos.");p.actualizar(local,visitante,fecha,capacidad,precio);return p;});}
    public void eliminar(long id){escribir(em->{verificarAdministrador(em);Partido p=em.find(Partido.class,id,LockModeType.PESSIMISTIC_WRITE);if(p==null)throw new IllegalArgumentException("Partido no encontrado.");if(!p.estaProgramado())throw new IllegalStateException("No se puede eliminar un partido cancelado o finalizado.");Long boletos=em.createQuery("select count(b) from Boleto b where b.partido.id=:id",Long.class).setParameter("id",id).getSingleResult();if(boletos>0)throw new IllegalArgumentException("No se puede eliminar un partido con boletos asociados.");em.remove(p);return null;});}

    public List<Partido> listarProgramados(){
        if(!Sesion.puedeVender() && !Sesion.puedeValidarAcceso()){
            throw new SecurityException("No tiene permiso para consultar partidos programados.");
        }

        try(EntityManager em=JPAUtil.getEntityManager()){
            return em.createQuery(
                            "from Partido p where p.estado=:estado order by p.fechaHora",
                            Partido.class)
                    .setParameter("estado","PROGRAMADO")
                    .getResultList();
        }
    }

    public Partido cancelar(long id,String motivo){
        return escribir(em->{
            Long usuarioId=verificarAdministrador(em);

            Partido p=em.find(Partido.class,id,LockModeType.PESSIMISTIC_WRITE);

            if(p==null){
                throw new IllegalArgumentException("Partido no encontrado.");
            }

            p.cancelar(usuarioId,motivo);

            return p;
        });
    }

    public Partido finalizar(long id){
        return escribir(em->{
            Long usuarioId=verificarAdministrador(em);

            Partido p=em.find(Partido.class,id,LockModeType.PESSIMISTIC_WRITE);

            if(p==null){
                throw new IllegalArgumentException("Partido no encontrado.");
            }

            p.finalizar(usuarioId);

            return p;
        });
    }

    private void verificarGestion(){
        if(!Sesion.puedeGestionarPartidos()){
            throw new SecurityException("Solo administración puede gestionar partidos.");
        }
    }

    private void verificarEstadisticas(){
        if(!Sesion.puedeVerEstadisticas()){
            throw new SecurityException("No tiene permiso para consultar estadísticas.");
        }
    }

    private Long verificarAdministrador(EntityManager em) {
        verificarGestion();
        Long usuarioId = Sesion.getUsuarioActual().getId();
        if (usuarioId == null) {
            throw new SecurityException("Usuario no identificado.");
        }
        Usuario usuario = em.find(
                Usuario.class,
                usuarioId,
                LockModeType.PESSIMISTIC_READ
        );

        if (usuario == null || !usuario.isActivo()
                || !"ADMIN".equals(usuario.getRol())) {

            throw new SecurityException(
                    "El usuario no tiene permisos de administrador."
            );
        }

        return usuarioId;
    }

    public ResumenGeneral resumenGeneral(){verificarEstadisticas();try(EntityManager em=JPAUtil.getEntityManager()){
        Long cantidadPartidos=em.createQuery("select count(p) from Partido p",Long.class).getSingleResult();
        Long capacidadTotal=em.createQuery("select coalesce(sum(p.capacidad),0) from Partido p where p.estado=:estado",Long.class).setParameter("estado","PROGRAMADO").getSingleResult();
        Long vendidosProgramados=em.createQuery("select count(b) from Boleto b where b.partido.estado=:estado",Long.class).setParameter("estado","PROGRAMADO").getSingleResult();
        Object[] boletos=em.createQuery("select count(b),count(b.fechaIngreso),coalesce(sum(b.precio),0) from Boleto b",Object[].class).getSingleResult();
        long vendidos=(Long)boletos[0];
        return new ResumenGeneral(Math.toIntExact(cantidadPartidos),vendidos,capacidadTotal-vendidosProgramados,(Long)boletos[1],(BigDecimal)boletos[2]);
    }}
    public List<DatosPartido> resumenPartidos(){verificarEstadisticas();try(EntityManager em=JPAUtil.getEntityManager()){return em.createQuery("from Partido p order by p.fechaHora",Partido.class).getResultList().stream().map(p->{Object[] r=em.createQuery("select count(b),count(b.fechaIngreso),coalesce(sum(b.precio),0) from Boleto b where b.partido.id=:id",Object[].class).setParameter("id",p.getId()).getSingleResult();int vendidos=((Long)r[0]).intValue();return new DatosPartido(p.getId(),p.getEncuentro(),p.getFechaHora().toLocalDate().toString(),p.getFechaHora().toLocalTime().toString(),p.getCapacidad(),vendidos,p.estaProgramado()?p.getCapacidad()-vendidos:0,((Long)r[1]).intValue(),"C$ "+r[2],p.getEstado());}).toList();}}
    private <T>T escribir(java.util.function.Function<EntityManager,T> operacion){try(EntityManager em=JPAUtil.getEntityManager()){EntityTransaction tx=em.getTransaction();try{tx.begin();T valor=operacion.apply(em);tx.commit();return valor;}catch(RuntimeException e){if(tx.isActive())tx.rollback();throw e;}}}
}