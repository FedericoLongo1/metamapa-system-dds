package ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.SugerenciaSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ISugerenciaSolicitudRepository extends JpaRepository<SugerenciaSolicitud, Long> {
}
