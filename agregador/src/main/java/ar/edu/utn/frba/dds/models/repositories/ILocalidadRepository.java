package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Lugar.Localidad;
import ar.edu.utn.frba.dds.models.entities.Lugar.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ILocalidadRepository extends JpaRepository<Localidad, Long> {
  boolean existsByNombre(String nombre);

  Localidad findByNombre(String nombre);

  Optional<Localidad> findByNombreAndProvincia(String departamentoNombre, Provincia provincia);
}
