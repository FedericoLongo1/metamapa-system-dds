package ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.SugerenciaRevision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ISugerenciaRevisionRepository extends JpaRepository<SugerenciaRevision,Long> {
}
