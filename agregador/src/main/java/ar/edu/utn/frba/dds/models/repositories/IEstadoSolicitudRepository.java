package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Solicitud.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IEstadoSolicitudRepository extends JpaRepository<EstadoSolicitud, Long> {
}
