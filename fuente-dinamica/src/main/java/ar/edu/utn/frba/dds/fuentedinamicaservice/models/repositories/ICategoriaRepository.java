package ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ICategoriaRepository extends JpaRepository<Categoria,Long> {



  Optional<Categoria> findFirstByNombre(String categoria);

  /*
  void agregarCategoria(String nombreCategoria);
  void catalogarHecho (Hecho unHecho, String nombreCategoria);
  boolean existeCategoria(String nombreCategoria);
*/
}

