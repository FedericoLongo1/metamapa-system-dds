package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.Set;

public interface ICriterioRepository extends JpaRepository<Criterio, Long>{
  Optional<Criterio> findByNombre(String nombre);
  /*
  Set<Criterio> getCriterios();

  Criterio criterioCorrespondiente(String nombre);

   */
}
