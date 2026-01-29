package ar.edu.utn.frba.dds.fuenteproxyservice.models.repositorios;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.entities.SolicitudEliminacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface ISolicitudEliminacionRepositorio  extends JpaRepository<SolicitudEliminacion, Long> {
    /*
    void agregar(SolicitudEliminacion solicitud);
    SolicitudEliminacion buscarPorID(Integer id);
    List<SolicitudEliminacion> buscarTodos();
    */
}
