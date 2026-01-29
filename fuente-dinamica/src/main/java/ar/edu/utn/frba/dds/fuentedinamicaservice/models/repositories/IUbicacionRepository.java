package ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Lugar.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IUbicacionRepository extends JpaRepository<Ubicacion, Long> {
}
