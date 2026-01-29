package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Collection;
import java.util.List;

public interface IFuenteRepository extends JpaRepository<Fuente, Long> {
  List<Fuente> findByIdIn(Collection<Long> ids);

  Fuente findFuenteByIdAndTipoFuente(Long id, String tipoFuente);

  /*
  List<Fuente> obtenerTodas();

  List<Integer> obtenerIdsFuentes();

  Fuente buscarFuente(Integer id);

  void cargarFuente(Fuente fuente);
   */

}
