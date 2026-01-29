package ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.HechoModificado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ICambiosRepository extends JpaRepository<HechoModificado, Long> {
}
