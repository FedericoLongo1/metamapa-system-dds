package ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.SolicitudDeModificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ISolicitudDeModificacionRepository extends JpaRepository<SolicitudDeModificacion,Long> {

  /*
  public void cargarSolicitud(SolicitudDeModificacion solicitud);

  public SolicitudDeModificacion buscarPorId(Long idSolicitud);

  public List<SolicitudDeModificacion> obtenerSolicitudes();
*/
}

