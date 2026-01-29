package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.dto.output.EstadisticasEliminacionDTO;
import ar.edu.utn.frba.dds.models.entities.Solicitud.SolicitudDeEliminacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ISolicitudesDeEliminacionRepository extends JpaRepository<SolicitudDeEliminacion, Long> {

  @Query("""
    SELECT new ar.edu.utn.frba.dds.models.dto.output.EstadisticasEliminacionDTO(
      s.id,
      s.estadoActual.id
    )
    FROM SolicitudDeEliminacion s
  """)
  List<EstadisticasEliminacionDTO> cantidadSolicitudesSpam();
}
