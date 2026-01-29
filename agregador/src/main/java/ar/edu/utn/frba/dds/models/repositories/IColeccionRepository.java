package ar.edu.utn.frba.dds.models.repositories;


import ar.edu.utn.frba.dds.models.entities.Info.Coleccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IColeccionRepository extends JpaRepository<Coleccion, String> {

  Page<Coleccion> findAll(Pageable pageable);

  @Query("""
    SELECT c
    FROM Coleccion c
    WHERE (:q IS NULL OR TRIM(:q) = ''
       OR LOWER(c.titulo)      LIKE LOWER(CONCAT('%', :q, '%'))
       OR LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :q, '%')))
    ORDER BY c.titulo ASC
  """)
  Page<Coleccion> buscarPorTexto(@Param("q") String q, Pageable pageable);
}
  /*
  void saveColeccion(Coleccion coleccion);

  List<Hecho> obtenerHechosDeUnaColeccion(String handle);

  Coleccion coleccionPorHandle(String handle);

  Set<Coleccion> getColecciones();

  void actualizarColecciones(List<Hecho> hechosNuevos);

  void eliminarColeccion(String handle);

   */








