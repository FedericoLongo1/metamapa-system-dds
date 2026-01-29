package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.archivos.Archivo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Map;

public interface IHechoRepository extends JpaRepository<Hecho, Long> {
  List<Hecho> findAllByArchivo(Archivo unArchivo);

  //List<Hecho> findAllByArchivoValue(String nombreArchivo);
/*
   void save(Hecho hecho);

   List<Hecho> obtenerHechos();

   Hecho hechosPorID(Integer idH);

   Map<Integer,Hecho> getHechos();

  void limpiarHechosArchivo(String path, List<Hecho> hechos);

  List<Map.Entry<Integer, Hecho>> obtenerHechosDeArchivo(Archivo archivo);

  Hecho obtenerHechoPorId(Integer idHecho);

 */
}
