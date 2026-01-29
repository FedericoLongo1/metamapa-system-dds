package ar.edu.utn.frba.dds.models.repositories.impl;

import ar.edu.utn.frba.dds.models.entities.Solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.models.repositories.ISolicitudesDeEliminacionRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;

@Repository
public class SolicitudesDeEliminacionRepository  {
/*
    private HashMap<Integer, SolicitudDeEliminacion> solicitudesDeEliminacion;
    private Integer idSolicitud = 1;

    public SolicitudesDeEliminacionRepository() {
        this.solicitudesDeEliminacion = new HashMap<>();
    }

    @Override
    public void agregarSolicitud(SolicitudDeEliminacion solicitud) {
        solicitudesDeEliminacion.put(idSolicitud, solicitud);
        idSolicitud++;
    }

    @Override
    public SolicitudDeEliminacion buscarSolEliminacionPorID(Integer idSolicitud) {
        SolicitudDeEliminacion solicitud = solicitudesDeEliminacion.get(idSolicitud);
        if (solicitud == null) {
            throw new NullPointerException("No existe la solicitud");
        }
        return solicitud;
    }

    @Override
    public List<SolicitudDeEliminacion> obtenerTodas(){
        return solicitudesDeEliminacion.values().stream().toList();
    }

 */
}