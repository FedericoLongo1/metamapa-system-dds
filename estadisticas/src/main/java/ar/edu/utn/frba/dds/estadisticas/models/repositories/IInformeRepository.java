package ar.edu.utn.frba.dds.estadisticas.models.repositories;

import ar.edu.utn.frba.dds.estadisticas.models.Informe;
import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IInformeRepository extends JpaRepository<Informe, Long> {
  Optional<Informe> findTopByOrderByIdDesc();

}
