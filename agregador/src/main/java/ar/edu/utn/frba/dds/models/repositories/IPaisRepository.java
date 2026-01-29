package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Lugar.Pais;
import ar.edu.utn.frba.dds.models.entities.Lugar.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IPaisRepository extends JpaRepository<Pais, Long> {

  Pais findByNombre(String nombre);
}
