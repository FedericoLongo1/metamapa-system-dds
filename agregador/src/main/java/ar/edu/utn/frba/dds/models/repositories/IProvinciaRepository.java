package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Lugar.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IProvinciaRepository extends JpaRepository<Provincia, Long> {
  boolean existsProvinciaByNombre(String nombre);

  Optional<Provincia> findByNombre(String nombre);
}
