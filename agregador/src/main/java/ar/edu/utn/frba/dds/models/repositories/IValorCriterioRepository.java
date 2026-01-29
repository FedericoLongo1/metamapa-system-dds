package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Info.criterios.ValorCriterio;
import ar.edu.utn.frba.dds.models.entities.Solicitud.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IValorCriterioRepository extends JpaRepository<ValorCriterio, Long> {
}
